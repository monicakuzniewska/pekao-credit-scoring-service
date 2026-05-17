package com.bank.creditscoring.service;

import com.bank.creditscoring.model.ApplicationStatus;
import com.bank.creditscoring.model.CreditApplication;
import com.bank.creditscoring.model.ScoringResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Core scoring engine that calculates credit scores based on financial indicators.
 * Uses a weighted scoring model aligned with banking risk assessment standards.
 */
@Component
public class CreditScoringEngine {

    private static final int BASE_SCORE = 300;
    private static final int MAX_SCORE = 850;
    private static final BigDecimal MAX_DEBT_TO_INCOME_RATIO = new BigDecimal("0.43");
    private static final BigDecimal INCOME_SCORE_WEIGHT = new BigDecimal("0.35");
    private static final BigDecimal DEBT_SCORE_WEIGHT = new BigDecimal("0.30");
    private static final BigDecimal EMPLOYMENT_SCORE_WEIGHT = new BigDecimal("0.20");
    private static final BigDecimal AMOUNT_SCORE_WEIGHT = new BigDecimal("0.15");

    public ScoringResult calculateScore(CreditApplication application) {
        int incomeScore = calculateIncomeScore(application.getAnnualIncome());
        int debtScore = calculateDebtScore(application.getExistingDebt(), application.getAnnualIncome());
        int employmentScore = calculateEmploymentScore(application.getEmploymentYears());
        int amountScore = calculateAmountScore(application.getRequestedAmount(), application.getAnnualIncome());

        BigDecimal weightedScore = BigDecimal.valueOf(incomeScore).multiply(INCOME_SCORE_WEIGHT)
                .add(BigDecimal.valueOf(debtScore).multiply(DEBT_SCORE_WEIGHT))
                .add(BigDecimal.valueOf(employmentScore).multiply(EMPLOYMENT_SCORE_WEIGHT))
                .add(BigDecimal.valueOf(amountScore).multiply(AMOUNT_SCORE_WEIGHT));

        int finalScore = Math.min(MAX_SCORE, BASE_SCORE + weightedScore.intValue());

        String riskCategory = determineRiskCategory(finalScore);
        ApplicationStatus recommendation = determineRecommendation(finalScore, application);
        String explanation = buildExplanation(finalScore, incomeScore, debtScore, employmentScore, amountScore);
        BigDecimal maxApproved = calculateMaxApprovedAmount(finalScore, application.getAnnualIncome());

        return new ScoringResult(finalScore, riskCategory, recommendation, explanation, maxApproved);
    }

    private int calculateIncomeScore(BigDecimal annualIncome) {
        if (annualIncome.compareTo(new BigDecimal("200000")) >= 0) return 550;
        if (annualIncome.compareTo(new BigDecimal("100000")) >= 0) return 450;
        if (annualIncome.compareTo(new BigDecimal("60000")) >= 0) return 350;
        if (annualIncome.compareTo(new BigDecimal("30000")) >= 0) return 250;
        return 150;
    }

    private int calculateDebtScore(BigDecimal existingDebt, BigDecimal annualIncome) {
        if (existingDebt == null || existingDebt.compareTo(BigDecimal.ZERO) == 0) return 550;

        BigDecimal debtToIncomeRatio = existingDebt.divide(annualIncome, 4, RoundingMode.HALF_UP);

        if (debtToIncomeRatio.compareTo(new BigDecimal("0.10")) <= 0) return 500;
        if (debtToIncomeRatio.compareTo(new BigDecimal("0.20")) <= 0) return 400;
        if (debtToIncomeRatio.compareTo(new BigDecimal("0.30")) <= 0) return 300;
        if (debtToIncomeRatio.compareTo(MAX_DEBT_TO_INCOME_RATIO) <= 0) return 200;
        return 50;
    }

    private int calculateEmploymentScore(Integer employmentYears) {
        if (employmentYears >= 10) return 550;
        if (employmentYears >= 5) return 450;
        if (employmentYears >= 3) return 350;
        if (employmentYears >= 1) return 250;
        return 100;
    }

    private int calculateAmountScore(BigDecimal requestedAmount, BigDecimal annualIncome) {
        BigDecimal amountToIncomeRatio = requestedAmount.divide(annualIncome, 4, RoundingMode.HALF_UP);

        if (amountToIncomeRatio.compareTo(new BigDecimal("1.0")) <= 0) return 550;
        if (amountToIncomeRatio.compareTo(new BigDecimal("2.0")) <= 0) return 450;
        if (amountToIncomeRatio.compareTo(new BigDecimal("3.0")) <= 0) return 350;
        if (amountToIncomeRatio.compareTo(new BigDecimal("5.0")) <= 0) return 200;
        return 50;
    }

    private String determineRiskCategory(int score) {
        if (score >= 750) return "LOW_RISK";
        if (score >= 650) return "MODERATE_RISK";
        if (score >= 550) return "ELEVATED_RISK";
        return "HIGH_RISK";
    }

    private ApplicationStatus determineRecommendation(int score, CreditApplication application) {
        if (score >= 700) return ApplicationStatus.APPROVED;
        if (score >= 600) return ApplicationStatus.MANUAL_REVIEW;
        return ApplicationStatus.REJECTED;
    }

    private String buildExplanation(int finalScore, int incomeScore, int debtScore,
                                     int employmentScore, int amountScore) {
        StringBuilder sb = new StringBuilder();
        sb.append("Credit score: ").append(finalScore).append(". ");
        sb.append("Income assessment: ").append(incomeScore >= 350 ? "strong" : "needs improvement").append(". ");
        sb.append("Debt assessment: ").append(debtScore >= 350 ? "healthy" : "concerning").append(". ");
        sb.append("Employment stability: ").append(employmentScore >= 350 ? "stable" : "limited history").append(". ");
        sb.append("Loan-to-income ratio: ").append(amountScore >= 350 ? "within range" : "high").append(".");
        return sb.toString();
    }

    private BigDecimal calculateMaxApprovedAmount(int score, BigDecimal annualIncome) {
        BigDecimal multiplier;
        if (score >= 750) multiplier = new BigDecimal("5.0");
        else if (score >= 700) multiplier = new BigDecimal("4.0");
        else if (score >= 650) multiplier = new BigDecimal("3.0");
        else if (score >= 600) multiplier = new BigDecimal("2.0");
        else multiplier = BigDecimal.ZERO;

        return annualIncome.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}
