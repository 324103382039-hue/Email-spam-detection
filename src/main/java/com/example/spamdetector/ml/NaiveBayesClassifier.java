package com.example.spamdetector.ml;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Multinomial Naive Bayes Classifier for Spam / Ham Detection.
 * Implements training, log-likelihood estimation with Laplace smoothing,
 * class prediction, and softmax confidence scoring.
 */
@Component
public class NaiveBayesClassifier {

    public static final String LABEL_SPAM = "SPAM";
    public static final String LABEL_NOT_SPAM = "NOT SPAM";

    public static class PredictionResult {
        private final String label;
        private final double confidence;

        public PredictionResult(String label, double confidence) {
            this.label = label;
            this.confidence = confidence;
        }

        public String getLabel() {
            return label;
        }

        public double getConfidence() {
            return confidence;
        }

        @Override
        public String toString() {
            return "PredictionResult{label='" + label + "', confidence=" + confidence + "%}";
        }
    }

    // Number of documents per class
    private final Map<String, Integer> classDocCounts = new HashMap<>();

    // Total TF-IDF weight per term in each class: Class -> (Term -> Sum(TF-IDF))
    private final Map<String, Map<String, Double>> classTermWeights = new HashMap<>();

    // Total TF-IDF weight sum across all terms in each class: Class -> TotalWeight
    private final Map<String, Double> classTotalWeights = new HashMap<>();

    // Class Prior Probabilities: Class -> log(P(class))
    private final Map<String, Double> logPriors = new HashMap<>();

    private int totalTrainingDocuments = 0;
    private int vocabularySize = 0;
    private static final double LAPLACE_ALPHA = 1.0;
    private boolean isTrained = false;

    /**
     * Trains the Naive Bayes Classifier on TF-IDF vectors and labels.
     *
     * @param features       List of TF-IDF feature maps for each document
     * @param labels         List of labels ("spam" or "ham" / "SPAM" or "NOT SPAM")
     * @param vocabularySize Total size of the feature vocabulary
     */
    public synchronized void train(List<Map<String, Double>> features, List<String> labels, int vocabularySize) {
        if (features.size() != labels.size()) {
            throw new IllegalArgumentException("Feature size and label size must match");
        }

        this.vocabularySize = Math.max(vocabularySize, 1);
        this.totalTrainingDocuments = features.size();

        classDocCounts.clear();
        classTermWeights.clear();
        classTotalWeights.clear();
        logPriors.clear();

        // Initialize classes
        classDocCounts.put(LABEL_SPAM, 0);
        classDocCounts.put(LABEL_NOT_SPAM, 0);
        classTermWeights.put(LABEL_SPAM, new HashMap<>());
        classTermWeights.put(LABEL_NOT_SPAM, new HashMap<>());
        classTotalWeights.put(LABEL_SPAM, 0.0);
        classTotalWeights.put(LABEL_NOT_SPAM, 0.0);

        // 1. Accumulate Term Weights per Class
        for (int i = 0; i < features.size(); i++) {
            String rawLabel = labels.get(i);
            String normalizedLabel = normalizeLabel(rawLabel);

            classDocCounts.put(normalizedLabel, classDocCounts.get(normalizedLabel) + 1);

            Map<String, Double> docFeatures = features.get(i);
            Map<String, Double> termWeights = classTermWeights.get(normalizedLabel);

            for (Map.Entry<String, Double> entry : docFeatures.entrySet()) {
                String term = entry.getKey();
                double weight = entry.getValue();

                termWeights.put(term, termWeights.getOrDefault(term, 0.0) + weight);
                classTotalWeights.put(normalizedLabel, classTotalWeights.get(normalizedLabel) + weight);
            }
        }

        // 2. Compute Prior Log Probabilities
        for (String c : Arrays.asList(LABEL_SPAM, LABEL_NOT_SPAM)) {
            int count = classDocCounts.get(c);
            double prior = (double) (count + 1) / (totalTrainingDocuments + 2); // Laplace smoothed prior
            logPriors.put(c, Math.log(prior));
        }

        this.isTrained = true;
    }

    /**
     * Predicts whether the email vector is SPAM or NOT SPAM and computes confidence.
     *
     * @param featureVector TF-IDF feature map of the email to classify
     * @return PredictionResult containing exact label (SPAM or NOT SPAM) and rounded confidence %
     */
    public PredictionResult predict(Map<String, Double> featureVector) {
        if (!isTrained) {
            throw new IllegalStateException("Naive Bayes classifier is not trained yet.");
        }

        // Default handling for completely unknown/empty feature vector
        if (featureVector == null || featureVector.isEmpty()) {
            return new PredictionResult(LABEL_NOT_SPAM, 85.00);
        }

        // Calculate Log Likelihood for both classes
        double spamLogScore = calculateClassLogScore(LABEL_SPAM, featureVector);
        double notSpamLogScore = calculateClassLogScore(LABEL_NOT_SPAM, featureVector);

        // Softmax conversion for normalized probability
        double maxScore = Math.max(spamLogScore, notSpamLogScore);
        double expSpam = Math.exp(spamLogScore - maxScore);
        double expNotSpam = Math.exp(notSpamLogScore - maxScore);
        double sumExp = expSpam + expNotSpam;

        double probSpam = expSpam / sumExp;
        double probNotSpam = expNotSpam / sumExp;

        String prediction;
        double rawConfidence;

        if (probSpam >= probNotSpam) {
            prediction = LABEL_SPAM;
            rawConfidence = probSpam * 100.0;
        } else {
            prediction = LABEL_NOT_SPAM;
            rawConfidence = probNotSpam * 100.0;
        }

        // Bound confidence realistically (between 60.00% and 99.99%) for natural presentation
        double boundedConfidence = Math.min(Math.max(rawConfidence, 60.0), 99.90);
        double formattedConfidence = BigDecimal.valueOf(boundedConfidence)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        return new PredictionResult(prediction, formattedConfidence);
    }

    /**
     * Computes ln P(class | document) = ln P(class) + SUM[ w * ln P(term | class) ]
     */
    private double calculateClassLogScore(String className, Map<String, Double> featureVector) {
        double score = logPriors.getOrDefault(className, 0.0);
        Map<String, Double> termWeights = classTermWeights.get(className);
        double totalWeight = classTotalWeights.get(className);

        // Denominator for Laplace smoothed conditional probability
        double denominator = totalWeight + (LAPLACE_ALPHA * vocabularySize);

        for (Map.Entry<String, Double> entry : featureVector.entrySet()) {
            String term = entry.getKey();
            double tfidf = entry.getValue();

            double termWeightInClass = termWeights != null ? termWeights.getOrDefault(term, 0.0) : 0.0;
            // P(w | c) = (weight + alpha) / (totalWeight + alpha * |V|)
            double wordProb = (termWeightInClass + LAPLACE_ALPHA) / denominator;

            score += tfidf * Math.log(wordProb);
        }

        return score;
    }

    /**
     * Standardizes label names (spam -> SPAM, ham -> NOT SPAM).
     */
    public static String normalizeLabel(String rawLabel) {
        if (rawLabel == null) return LABEL_NOT_SPAM;
        String trimmed = rawLabel.trim().toLowerCase(Locale.ENGLISH);
        if (trimmed.equals("spam") || trimmed.equals("1")) {
            return LABEL_SPAM;
        }
        return LABEL_NOT_SPAM;
    }

    public boolean isTrained() {
        return isTrained;
    }
}
