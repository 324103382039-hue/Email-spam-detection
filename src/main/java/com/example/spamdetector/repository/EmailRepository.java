package com.example.spamdetector.repository;

import com.example.spamdetector.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for Email prediction records.
 */
@Repository
public interface EmailRepository extends JpaRepository<Email, Long> {

    /**
     * Retrieves all checked email records ordered by most recent first.
     */
    List<Email> findAllByOrderByCheckedAtDesc();

    /**
     * Counts the number of emails matching a specific prediction (e.g. SPAM or NOT SPAM).
     */
    long countByPrediction(String prediction);
}
