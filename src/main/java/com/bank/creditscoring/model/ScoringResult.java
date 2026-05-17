package com.bank.creditscoring.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Value object representing the result of a credit scoring calculation.
 */
public class ScoringResult {

    private final int score;
    private final String riskCategory;
    private final ApplicationStatus recommendation;
    private final String explanation;
    private final BigDecimal maxApprovedAmount;
    private final LocalDateTime calculatedAt;

    public ScoringResult(int score, String riskCategory, ApplicationStatus recommendation,
                         String explanation, BigDecimal maxApprovedAmount) {
        this.score = score;
        this.riskCategory = riskCategory;
        this.recommendation = recommendation;
        this.explanation = explanation;
        this.maxApprovedAmount = maxApprovedAmount;
        this.calculatedAt = LocalDateTime.now();
    }

    public int getScore() {
        return score;
    }

    public String getRiskCategory() {
        return riskCategory;
    }

    public ApplicationStatus getRecommendation() {
        return recommendation;
    }

    public String getExplanation() {
        return explanation;
    }

    public BigDecimal getMaxApprovedAmount() {
        return maxApprovedAmount;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }
}
