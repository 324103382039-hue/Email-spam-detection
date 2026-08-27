package com.example.spamdetector.ml;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Text Preprocessor for Email Spam Detection.
 * Performs lowercase conversion, punctuation removal, tokenization,
 * and stop-word filtering.
 */
@Component
public class TextPreprocessor {

    // Common English Stop Words Set
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "a", "about", "above", "after", "again", "against", "all", "am", "an", "and",
            "any", "are", "aren't", "as", "at", "be", "because", "been", "before", "being",
            "below", "between", "both", "but", "by", "can't", "cannot", "could", "couldn't",
            "did", "didn't", "do", "does", "doesn't", "doing", "don't", "down", "during",
            "each", "few", "for", "from", "further", "had", "hadn't", "has", "hasn't",
            "have", "haven't", "having", "he", "he'd", "he'll", "he's", "her", "here",
            "here's", "hers", "herself", "him", "himself", "his", "how", "how's", "i",
            "i'd", "i'll", "i'm", "i've", "if", "in", "into", "is", "isn't", "it", "it's",
            "its", "itself", "let's", "me", "more", "most", "mustn't", "my", "myself",
            "no", "nor", "not", "of", "off", "on", "once", "only", "or", "other", "ought",
            "our", "ours", "ourselves", "out", "over", "own", "same", "shan't", "she",
            "she'd", "she'll", "she's", "should", "shouldn't", "so", "some", "such", "than",
            "that", "that's", "the", "their", "theirs", "them", "themselves", "then", "there",
            "there's", "these", "they", "they'd", "they'll", "they're", "they've", "this",
            "those", "through", "to", "too", "under", "until", "up", "very", "was", "wasn't",
            "we", "we'd", "we'll", "we're", "we've", "were", "weren't", "what", "what's",
            "when", "when's", "where", "where's", "which", "while", "who", "who's", "whom",
            "why", "why's", "with", "won't", "would", "wouldn't", "you", "you'd", "you'll",
            "you're", "you've", "your", "yours", "yourself", "yourselves"
    ));

    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-zA-Z0-9\\s]");
    private static final Pattern MULTIPLE_SPACES = Pattern.compile("\\s+");

    /**
     * Preprocesses raw text into a cleaned list of word tokens.
     *
     * @param rawText Raw email subject or body text
     * @return List of cleaned tokens without stopwords
     */
    public List<String> preprocess(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return Collections.emptyList();
        }

        // 1. Convert to Lowercase
        String lower = rawText.toLowerCase(Locale.ENGLISH);

        // 2. Remove URLs (http, https, www)
        lower = lower.replaceAll("https?://\\S+|www\\.\\S+", " ");

        // 3. Remove punctuation and non-alphanumeric characters
        String cleaned = NON_ALPHANUMERIC.matcher(lower).replaceAll(" ");

        // 4. Tokenization by splitting on whitespace
        String[] tokens = MULTIPLE_SPACES.split(cleaned.trim());

        List<String> resultTokens = new ArrayList<>();
        for (String token : tokens) {
            token = token.trim();
            // 5. Filter out empty, single character tokens and stop words
            if (token.length() >= 2 && !STOP_WORDS.contains(token)) {
                resultTokens.add(token);
            }
        }

        return resultTokens;
    }
}
