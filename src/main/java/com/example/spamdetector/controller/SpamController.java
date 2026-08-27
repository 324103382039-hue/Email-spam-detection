package com.example.spamdetector.controller;

import com.example.spamdetector.dto.DashboardStats;
import com.example.spamdetector.dto.EmailRequest;
import com.example.spamdetector.dto.EmailResponse;
import com.example.spamdetector.service.SpamDetectionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * REST Controller providing endpoints for Email Spam Detection,
 * History retrieval, and Dashboard statistics.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SpamController {

    private final SpamDetectionService spamService;

    @Autowired
    public SpamController(SpamDetectionService spamService) {
        this.spamService = spamService;
    }

    /**
     * Endpoint to classify an email as SPAM or NOT SPAM.
     *
     * POST /api/predict
     * Body: { "subject": "...", "message": "..." }
     */
    @PostMapping("/predict")
    public ResponseEntity<?> predictEmail(@Valid @RequestBody(required = false) EmailRequest request) {
        if (request == null || request.isCompletelyEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Collections.singletonMap("error", "Please enter an email before checking."));
        }

        try {
            EmailResponse response = spamService.predictAndSave(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Collections.singletonMap("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error", "An error occurred while analyzing the email: " + e.getMessage()));
        }
    }

    /**
     * Endpoint to retrieve historical email predictions.
     *
     * GET /api/emails
     */
    @GetMapping("/emails")
    public ResponseEntity<List<EmailResponse>> getEmailHistory() {
        List<EmailResponse> history = spamService.getEmailHistory();
        return ResponseEntity.ok(history);
    }

    /**
     * Endpoint to retrieve dashboard statistics.
     *
     * GET /api/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getDashboardStats() {
        DashboardStats stats = spamService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * Health check endpoint to verify backend status.
     *
     * GET /api/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Collections.singletonMap("status", "UP"));
    }
}
