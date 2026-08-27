package com.example.spamdetector.dto;

import java.time.LocalDateTime;

/**
 * Response DTO returned after checking an email.
 */
public class EmailResponse {

    private Long id;
    private String subject;
    private String message;
    private String prediction;  // "SPAM" or "NOT SPAM"
    private double confidence;  // e.g. 96.50
    private LocalDateTime checkedAt;

    public EmailResponse() {
    }

    public EmailResponse(String prediction, double confidence) {
        this.prediction = prediction;
        this.confidence = confidence;
    }

    public EmailResponse(Long id, String subject, String message, String prediction, double confidence, LocalDateTime checkedAt) {
        this.id = id;
        this.subject = subject;
        this.message = message;
        this.prediction = prediction;
        this.confidence = confidence;
        this.checkedAt = checkedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPrediction() {
        return prediction;
    }

    public void setPrediction(String prediction) {
        this.prediction = prediction;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(LocalDateTime checkedAt) {
        this.checkedAt = checkedAt;
    }
}
