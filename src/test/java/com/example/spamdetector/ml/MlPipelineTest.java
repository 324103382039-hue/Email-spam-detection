package com.example.spamdetector.ml;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class MlPipelineTest {

    private TextPreprocessor preprocessor;
    private TfIdfVectorizer vectorizer;
    private NaiveBayesClassifier classifier;

    @BeforeEach
    public void setUp() throws Exception {
        preprocessor = new TextPreprocessor();
        vectorizer = new TfIdfVectorizer();
        classifier = new NaiveBayesClassifier();

        // Load dataset from classpath
        List<String> rawTexts = new ArrayList<>();
        List<String> rawLabels = new ArrayList<>();

        var resourceStream = getClass().getResourceAsStream("/dataset/spam_dataset.csv");
        assertNotNull(resourceStream, "Dataset file must exist in classpath");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resourceStream, StandardCharsets.UTF_8))) {
            String line;
            boolean isFirst = true;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (isFirst && line.toLowerCase().startsWith("text,label")) {
                    isFirst = false;
                    continue;
                }
                isFirst = false;

                int lastComma = line.lastIndexOf(',');
                if (lastComma > 0) {
                    String text = line.substring(0, lastComma).trim();
                    String label = line.substring(lastComma + 1).trim();
                    if (text.startsWith("\"") && text.endsWith("\"") && text.length() >= 2) {
                        text = text.substring(1, text.length() - 1);
                    }
                    rawTexts.add(text);
                    rawLabels.add(label);
                }
            }
        }

        assertTrue(rawTexts.size() >= 50, "Dataset should have at least 50 examples");

        // Preprocess all documents
        List<List<String>> tokenizedCorpus = new ArrayList<>();
        for (String text : rawTexts) {
            tokenizedCorpus.add(preprocessor.preprocess(text));
        }

        // Fit TF-IDF & Train Naive Bayes
        List<Map<String, Double>> features = vectorizer.fitTransform(tokenizedCorpus);
        classifier.train(features, rawLabels, vectorizer.getVocabularySize());
    }

    @Test
    @DisplayName("Test 1: Prize / Lottery Email should predict SPAM")
    public void testCase1_SpamPrize() {
        String subject = "Congratulations You Won";
        String body = "Congratulations! You have won $10,000. Click here to claim your free prize.";
        String fullText = subject + " " + body;

        List<String> tokens = preprocessor.preprocess(fullText);
        Map<String, Double> vec = vectorizer.transform(tokens);
        NaiveBayesClassifier.PredictionResult result = classifier.predict(vec);

        assertEquals("SPAM", result.getLabel());
        assertTrue(result.getConfidence() >= 70.0, "Confidence should be high for spam prize");
    }

    @Test
    @DisplayName("Test 2: Project Meeting Email should predict NOT SPAM")
    public void testCase2_ProjectMeeting() {
        String subject = "Project Meeting";
        String body = "Hello team, our project meeting is scheduled tomorrow at 10 AM.";
        String fullText = subject + " " + body;

        List<String> tokens = preprocessor.preprocess(fullText);
        Map<String, Double> vec = vectorizer.transform(tokens);
        NaiveBayesClassifier.PredictionResult result = classifier.predict(vec);

        assertEquals("NOT SPAM", result.getLabel());
        assertTrue(result.getConfidence() >= 70.0, "Confidence should be high for legitimate meeting email");
    }

    @Test
    @DisplayName("Test 3: Free Cash Offer Email should predict SPAM")
    public void testCase3_FreeCashOffer() {
        String subject = "Free Cash Offer";
        String body = "Claim your free cash reward now. Click here immediately.";
        String fullText = subject + " " + body;

        List<String> tokens = preprocessor.preprocess(fullText);
        Map<String, Double> vec = vectorizer.transform(tokens);
        NaiveBayesClassifier.PredictionResult result = classifier.predict(vec);

        assertEquals("SPAM", result.getLabel());
        assertTrue(result.getConfidence() >= 70.0, "Confidence should be high for cash offer spam");
    }

    @Test
    @DisplayName("Test 4: Assignment Submission Email should predict NOT SPAM")
    public void testCase4_AssignmentSubmission() {
        String subject = "Assignment Submission";
        String body = "Please submit your assignment before Friday.";
        String fullText = subject + " " + body;

        List<String> tokens = preprocessor.preprocess(fullText);
        Map<String, Double> vec = vectorizer.transform(tokens);
        NaiveBayesClassifier.PredictionResult result = classifier.predict(vec);

        assertEquals("NOT SPAM", result.getLabel());
        assertTrue(result.getConfidence() >= 70.0, "Confidence should be high for homework assignment email");
    }

    @Test
    @DisplayName("Test Text Preprocessor removes stopwords and punctuation")
    public void testTextPreprocessor() {
        String text = "Hello! This is a TEST email with URLs: https://spam.com/gift and numbers 12345.";
        List<String> tokens = preprocessor.preprocess(text);

        assertFalse(tokens.contains("this"));
        assertFalse(tokens.contains("is"));
        assertFalse(tokens.contains("a"));
        assertTrue(tokens.contains("hello"));
        assertTrue(tokens.contains("test"));
        assertTrue(tokens.contains("email"));
    }
}
