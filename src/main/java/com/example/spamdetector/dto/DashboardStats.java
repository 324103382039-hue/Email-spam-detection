package com.example.spamdetector.dto;

/**
 * DTO for aggregated dashboard metrics.
 */
public class DashboardStats {

    private long totalEmails;
    private long spamEmails;
    private long notSpamEmails;
    private double spamPercentage;

    public DashboardStats() {
    }

    public DashboardStats(long totalEmails, long spamEmails, long notSpamEmails, double spamPercentage) {
        this.totalEmails = totalEmails;
        this.spamEmails = spamEmails;
        this.notSpamEmails = notSpamEmails;
        this.spamPercentage = spamPercentage;
    }

    public long getTotalEmails() {
        return totalEmails;
    }

    public void setTotalEmails(long totalEmails) {
        this.totalEmails = totalEmails;
    }

    public long getSpamEmails() {
        return spamEmails;
    }

    public void setSpamEmails(long spamEmails) {
        this.spamEmails = spamEmails;
    }

    public long getNotSpamEmails() {
        return notSpamEmails;
    }

    public void setNotSpamEmails(long notSpamEmails) {
        this.notSpamEmails = notSpamEmails;
    }

    public double getSpamPercentage() {
        return spamPercentage;
    }

    public void setSpamPercentage(double spamPercentage) {
        this.spamPercentage = spamPercentage;
    }
}
