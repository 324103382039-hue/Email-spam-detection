package com.example.spamdetector.ml;

import org.springframework.stereotype.Component;

import java.util.*;

/**
 * TF-IDF (Term Frequency - Inverse Document Frequency) Vectorizer.
 * Extracts numerical feature vectors from tokenized text documents.
 */
@Component
public class TfIdfVectorizer {

    // Term -> Document Frequency (number of documents containing term)
    private final Map<String, Integer> documentFrequencies = new HashMap<>();

    // Term -> Calculated IDF Weight
    private final Map<String, Double> idfWeights = new HashMap<>();

    // Vocabulary mapping: Term -> Index
    private final Map<String, Integer> vocabulary = new HashMap<>();

    private int totalDocuments = 0;
    private boolean isFitted = false;

    /**
     * Fits the vectorizer on the collection of tokenized documents.
     * Computes the vocabulary and IDF weights.
     *
     * @param corpus List of tokenized documents
     */
    public synchronized void fit(List<List<String>> corpus) {
        documentFrequencies.clear();
        idfWeights.clear();
        vocabulary.clear();
        totalDocuments = corpus.size();

        int vocabIndex = 0;

        // 1. Calculate Document Frequencies (DF)
        for (List<String> document : corpus) {
            Set<String> uniqueTermsInDoc = new HashSet<>(document);
            for (String term : uniqueTermsInDoc) {
                documentFrequencies.put(term, documentFrequencies.getOrDefault(term, 0) + 1);
                if (!vocabulary.containsKey(term)) {
                    vocabulary.put(term, vocabIndex++);
                }
            }
        }

        // 2. Compute Smoothed IDF weights: IDF(t) = ln((N + 1) / (DF(t) + 1)) + 1
        for (Map.Entry<String, Integer> entry : documentFrequencies.entrySet()) {
            String term = entry.getKey();
            int df = entry.getValue();
            double idf = Math.log((double) (totalDocuments + 1) / (df + 1)) + 1.0;
            idfWeights.put(term, idf);
        }

        isFitted = true;
    }

    /**
     * Transforms a tokenized document into a TF-IDF feature map (Term -> TF-IDF score).
     *
     * @param tokens Cleaned token list of the input document
     * @return Map of term to its TF-IDF weight
     */
    public Map<String, Double> transform(List<String> tokens) {
        Map<String, Double> tfIdfMap = new HashMap<>();
        if (tokens == null || tokens.isEmpty() || !isFitted) {
            return tfIdfMap;
        }

        // 1. Calculate Term Frequencies (TF)
        Map<String, Integer> termCounts = new HashMap<>();
        for (String token : tokens) {
            termCounts.put(token, termCounts.getOrDefault(token, 0) + 1);
        }

        int docLength = tokens.size();

        // 2. Compute TF-IDF for known vocabulary terms
        double sumSquares = 0.0;
        for (Map.Entry<String, Integer> entry : termCounts.entrySet()) {
            String term = entry.getKey();
            int count = entry.getValue();

            // Only consider terms in fitted vocabulary
            if (idfWeights.containsKey(term)) {
                double tf = (double) count / docLength;
                double idf = idfWeights.get(term);
                double tfidf = tf * idf;
                tfIdfMap.put(term, tfidf);
                sumSquares += tfidf * tfidf;
            }
        }

        // 3. Optional L2 Normalization
        if (sumSquares > 0.0) {
            double norm = Math.sqrt(sumSquares);
            for (Map.Entry<String, Double> entry : tfIdfMap.entrySet()) {
                entry.setValue(entry.getValue() / norm);
            }
        }

        return tfIdfMap;
    }

    /**
     * Fits on the corpus and transforms all documents.
     */
    public List<Map<String, Double>> fitTransform(List<List<String>> corpus) {
        fit(corpus);
        List<Map<String, Double>> result = new ArrayList<>();
        for (List<String> doc : corpus) {
            result.add(transform(doc));
        }
        return result;
    }

    public Map<String, Integer> getVocabulary() {
        return Collections.unmodifiableMap(vocabulary);
    }

    public int getVocabularySize() {
        return vocabulary.size();
    }

    public boolean isFitted() {
        return isFitted;
    }
}
