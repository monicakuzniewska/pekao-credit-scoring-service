package com.bank.creditscoring.service;

import com.bank.creditscoring.model.ApplicationStatus;
import com.bank.creditscoring.model.CreditApplication;
import com.bank.creditscoring.model.ScoringResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreditScoringEngineTest {

    private CreditScoringEngine engine;

    @BeforeEach
    void setUp() {
        engine = new CreditScoringEngine();
    }

    @Test
    void shouldApproveHighIncomeLowDebtApplication() {
        CreditApplication application = createApplication(
                new BigDecimal("150000"),
                new BigDecimal("50000"),
                8,
                new BigDecimal("10000")
        );

        ScoringResult result = engine.calculateScore(application);

        assertNotNull(result);
        assertTrue(result.getScore() >= 700, "Score should be >= 700 for approval");
        assertEquals(ApplicationStatus.APPROVED, result.getRecommendation());
        assertEquals("LOW_RISK", result.getRiskCategory());
        assertNotNull(result.getExplanation());
        assertTrue(result.getMaxApprovedAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void shouldRejectHighDebtLowIncomeApplication() {
        CreditApplication application = createApplication(
                new BigDecimal("25000"),
                new BigDecimal("100000"),
                1,
                new BigDecimal("20000")
        );

        ScoringResult result = engine.calculateScore(application);

        assertNotNull(result);
        assertTrue(result.getScore() < 600, "Score should be < 600 for rejection");
        assertEquals(ApplicationStatus.REJECTED, result.getRecommendation());
        assertEquals("HIGH_RISK", result.getRiskCategory());
    }

    @Test
    void shouldFlagBorderlineApplicationForManualReview() {
        CreditApplication application = createApplication(
                new BigDecimal("65000"),
                new BigDecimal("80000"),
                4,
                new BigDecimal("15000")
        );

        ScoringResult result = engine.calculateScore(application);

        assertNotNull(result);
        assertTrue(result.getScore() >= 600 && result.getScore() < 700,
                "Borderline score should be between 600-699, was: " + result.getScore());
        assertEquals(ApplicationStatus.MANUAL_REVIEW, result.getRecommendation());
    }

    @Test
    void shouldHandleZeroExistingDebt() {
        CreditApplication application = createApplication(
                new BigDecimal("80000"),
                new BigDecimal("50000"),
                5,
                BigDecimal.ZERO
        );

        ScoringResult result = engine.calculateScore(application);

        assertNotNull(result);
        assertTrue(result.getScore() >= 650, "Zero debt should boost score");
    }

    @Test
    void shouldHandleNullExistingDebt() {
        CreditApplication application = createApplication(
                new BigDecimal("80000"),
                new BigDecimal("50000"),
                5,
                null
        );

        ScoringResult result = engine.calculateScore(application);

        assertNotNull(result);
        assertTrue(result.getScore() >= 650, "Null debt should be treated as zero debt");
    }

    @Test
    void shouldCalculateMaxApprovedAmount() {
        CreditApplication application = createApplication(
                new BigDecimal("100000"),
                new BigDecimal("30000"),
                10,
                new BigDecimal("5000")
        );

        ScoringResult result = engine.calculateScore(application);

        assertNotNull(result.getMaxApprovedAmount());
        if (result.getScore() >= 750) {
            assertEquals(0, result.getMaxApprovedAmount().compareTo(new BigDecimal("500000.00")));
        } else if (result.getScore() >= 700) {
            assertEquals(0, result.getMaxApprovedAmount().compareTo(new BigDecimal("400000.00")));
        }
    }

    @Test
    void shouldScoreConsistentlyForSameInput() {
        CreditApplication application = createApplication(
                new BigDecimal("75000"),
                new BigDecimal("60000"),
                6,
                new BigDecimal("12000")
        );

        ScoringResult result1 = engine.calculateScore(application);
        ScoringResult result2 = engine.calculateScore(application);

        assertEquals(result1.getScore(), result2.getScore());
        assertEquals(result1.getRiskCategory(), result2.getRiskCategory());
        assertEquals(result1.getRecommendation(), result2.getRecommendation());
    }

    private CreditApplication createApplication(BigDecimal annualIncome, BigDecimal requestedAmount,
                                                  int employmentYears, BigDecimal existingDebt) {
        CreditApplication app = new CreditApplication();
        app.setApplicantId("TEST-001");
        app.setApplicantName("Test Applicant");
        app.setAnnualIncome(annualIncome);
        app.setRequestedAmount(requestedAmount);
        app.setEmploymentYears(employmentYears);
        app.setExistingDebt(existingDebt);
        return app;
    }
}
