package com.example.spamdetector.dto;

import jakarta.validation.constraints.Size;

/**
 * Request DTO for email classification.
 */
public class EmailRequest {

    @Size(max = 500, message = "Subject cannot exceed 500 characters")
    private String subject;

    @Size(max = 50000, message = "Message is too long")
    private String message;

    public EmailRequest() {
    }

    public EmailRequest(String subject, String message) {
        this.subject = subject;
        this.message = message;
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

    /**
     * Checks if both subject and message are blank.
     */
    public boolean isCompletelyEmpty() {
        boolean subjectEmpty = subject == null || subject.trim().isEmpty();
        boolean messageEmpty = message == null || message.trim().isEmpty();
        return subjectEmpty && messageEmpty;
    }
}
