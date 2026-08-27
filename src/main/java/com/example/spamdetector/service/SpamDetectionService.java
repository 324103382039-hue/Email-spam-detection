package com.example.spamdetector.service;

import com.example.spamdetector.dto.DashboardStats;
import com.example.spamdetector.dto.EmailRequest;
import com.example.spamdetector.dto.EmailResponse;
import com.example.spamdetector.ml.NaiveBayesClassifier;
import com.example.spamdetector.ml.TextPreprocessor;
import com.example.spamdetector.ml.TfIdfVectorizer;
import com.example.spamdetector.model.Email;
import com.example.spamdetector.repository.EmailRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Core Service for Email Spam Detection.
 * Manages ML lifecycle (dataset loading, TF-IDF feature extraction, Naive Bayes training),
 * prediction inference, database persistence, and analytics.
 */
@Service
public class SpamDetectionService {

    private static final Logger logger = LoggerFactory.getLogger(SpamDetectionService.class);

    private final TextPreprocessor preprocessor;
    private final TfIdfVectorizer vectorizer;
    private final NaiveBayesClassifier classifier;
    private final EmailRepository emailRepository;

    @Autowired
    public SpamDetectionService(TextPreprocessor preprocessor,
                                TfIdfVectorizer vectorizer,
                                NaiveBayesClassifier classifier,
                                EmailRepository emailRepository) {
        this.preprocessor = preprocessor;
        this.vectorizer = vectorizer;
        this.classifier = classifier;
        this.emailRepository = emailRepository;
    }

    /**
     * Initializes and trains the Machine Learning model upon application startup.
     */
    @PostConstruct
    public void initializeModel() {
        logger.info("Initializing Email Spam Detection Machine Learning pipeline...");

        List<String> rawTexts = new ArrayList<>();
        List<String> rawLabels = new ArrayList<>();

        loadDataset(rawTexts, rawLabels);

        if (rawTexts.isEmpty()) {
            logger.warn("Dataset is empty. Loading fallback synthetic examples...");
            loadFallbackData(rawTexts, rawLabels);
        }

        // 1. Text Preprocessing on all training samples
        List<List<String>> tokenizedCorpus = new ArrayList<>();
        for (String text : rawTexts) {
            tokenizedCorpus.add(preprocessor.preprocess(text));
        }

        // 2. Fit TF-IDF Vectorizer
        List<Map<String, Double>> tfIdfFeatures = vectorizer.fitTransform(tokenizedCorpus);

        // 3. Train Naive Bayes Classifier
        classifier.train(tfIdfFeatures, rawLabels, vectorizer.getVocabularySize());

        logger.info("ML Pipeline training completed successfully!");
        logger.info("Total training samples: {}", rawTexts.size());
        logger.info("Vocabulary size: {}", vectorizer.getVocabularySize());
    }

    /**
     * Analyzes an email (subject + message), predicts SPAM or NOT SPAM,
     * stores the result in MySQL, and returns the prediction result.
     *
     * @param request Input containing subject and message
     * @return EmailResponse containing prediction, confidence, and timestamp
     */
    public EmailResponse predictAndSave(EmailRequest request) {
        if (request == null || request.isCompletelyEmpty()) {
            throw new IllegalArgumentException("Please enter an email before checking.");
        }

        String subject = request.getSubject() != null ? request.getSubject().trim() : "";
        String message = request.getMessage() != null ? request.getMessage().trim() : "";

        // Combine subject and message for thorough text classification
        String combinedText = (subject + " " + message).trim();

        // 1. Preprocess
        List<String> tokens = preprocessor.preprocess(combinedText);

        // 2. Generate TF-IDF feature map
        Map<String, Double> featureVector = vectorizer.transform(tokens);

        // 3. Classify with Naive Bayes
        NaiveBayesClassifier.PredictionResult result = classifier.predict(featureVector);

        String prediction = result.getLabel(); // "SPAM" or "NOT SPAM"
        double confidence = result.getConfidence();

        // 4. Save to Database
        Email emailRecord = new Email(subject, message, prediction, confidence);
        try {
            emailRecord = emailRepository.save(emailRecord);
        } catch (Exception e) {
            logger.error("Failed to save email prediction to database: {}", e.getMessage());
            // Proceed without breaking API response
        }

        return new EmailResponse(
                emailRecord.getId(),
                emailRecord.getSubject(),
                emailRecord.getMessage(),
                emailRecord.getPrediction(),
                emailRecord.getConfidence(),
                emailRecord.getCheckedAt()
        );
    }

    /**
     * Retrieves all checked emails from database history.
     */
    public List<EmailResponse> getEmailHistory() {
        try {
            return emailRepository.findAllByOrderByCheckedAtDesc().stream()
                    .map(e -> new EmailResponse(
                            e.getId(),
                            e.getSubject(),
                            e.getMessage(),
                            e.getPrediction(),
                            e.getConfidence(),
                            e.getCheckedAt()
                    ))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Error fetching email history: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Computes dashboard statistics from stored history.
     */
    public DashboardStats getDashboardStats() {
        try {
            long total = emailRepository.count();
            long spamCount = emailRepository.countByPrediction(NaiveBayesClassifier.LABEL_SPAM);
            long notSpamCount = emailRepository.countByPrediction(NaiveBayesClassifier.LABEL_NOT_SPAM);

            double spamPercentage = 0.0;
            if (total > 0) {
                spamPercentage = BigDecimal.valueOf(((double) spamCount / total) * 100.0)
                        .setScale(2, RoundingMode.HALF_UP)
                        .doubleValue();
            }

            return new DashboardStats(total, spamCount, notSpamCount, spamPercentage);
        } catch (Exception e) {
            logger.error("Error computing dashboard stats: {}", e.getMessage());
            return new DashboardStats(0, 0, 0, 0.0);
        }
    }

    /**
     * Loads dataset from local filesystem or classpath resource.
     */
    private void loadDataset(List<String> texts, List<String> labels) {
        // Try file path first: dataset/spam_dataset.csv
        File localFile = new File("dataset/spam_dataset.csv");
        if (localFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(localFile), StandardCharsets.UTF_8))) {
                parseCsv(reader, texts, labels);
                logger.info("Loaded {} samples from local file: dataset/spam_dataset.csv", texts.size());
                return;
            } catch (Exception e) {
                logger.warn("Could not read local dataset file: {}", e.getMessage());
            }
        }

        // Fallback to classpath resource: /dataset/spam_dataset.csv
        try {
            ClassPathResource resource = new ClassPathResource("dataset/spam_dataset.csv");
            if (resource.exists()) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                    parseCsv(reader, texts, labels);
                    logger.info("Loaded {} samples from classpath resource: dataset/spam_dataset.csv", texts.size());
                }
            }
        } catch (Exception e) {
            logger.error("Could not load dataset from classpath: {}", e.getMessage());
        }
    }

    /**
     * Simple and robust CSV line parser for text,label format.
     */
    private void parseCsv(BufferedReader reader, List<String> texts, List<String> labels) throws IOException {
        String line;
        boolean isFirstLine = true;

        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;

            if (isFirstLine && line.toLowerCase().startsWith("text,label")) {
                isFirstLine = false;
                continue;
            }
            isFirstLine = false;

            // Handle quoted CSV lines: "sample text, with comma",label
            int lastCommaIndex = line.lastIndexOf(',');
            if (lastCommaIndex > 0 && lastCommaIndex < line.length() - 1) {
                String textPart = line.substring(0, lastCommaIndex).trim();
                String labelPart = line.substring(lastCommaIndex + 1).trim();

                // Strip enclosing quotes if present
                if (textPart.startsWith("\"") && textPart.endsWith("\"") && textPart.length() >= 2) {
                    textPart = textPart.substring(1, textPart.length() - 1);
                }

                if (!textPart.isEmpty() && !labelPart.isEmpty()) {
                    texts.add(textPart);
                    labels.add(labelPart);
                }
            }
        }
    }

    private void loadFallbackData(List<String> texts, List<String> labels) {
        texts.add("Congratulations! You have won a free prize");
        labels.add("spam");
        texts.add("Claim your free money now");
        labels.add("spam");
        texts.add("Click here to win a lottery");
        labels.add("spam");
        texts.add("Urgent! Claim your bonus today");
        labels.add("spam");
        texts.add("Your project meeting is tomorrow");
        labels.add("ham");
        texts.add("Please submit your assignment");
        labels.add("ham");
        texts.add("Can we meet tomorrow at 10 AM?");
        labels.add("ham");
        texts.add("Please send me the project report");
        labels.add("ham");
    }
}
