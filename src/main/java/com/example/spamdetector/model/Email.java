package com.example.spamdetector.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * JPA Entity representing a checked Email and its spam classification result.
 */
@Entity
@Table(name = "emails")
public class Email {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "subject", length = 500)
    private String subject;

    @Lob
    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "prediction", nullable = false, length = 20)
    private String prediction; // "SPAM" or "NOT SPAM"

    @Column(name = "confidence", nullable = false)
    private double confidence; // e.g. 96.50

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    public Email() {
        this.checkedAt = LocalDateTime.now();
    }

    public Email(String subject, String message, String prediction, double confidence) {
        this.subject = subject;
        this.message = message;
        this.prediction = prediction;
        this.confidence = confidence;
        this.checkedAt = LocalDateTime.now();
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

    @Override
    public String toString() {
        return "Email{" +
                "id=" + id +
                ", subject='" + subject + '\'' +
                ", prediction='" + prediction + '\'' +
                ", confidence=" + confidence +
                ", checkedAt=" + checkedAt +
                '}';
    }
}
