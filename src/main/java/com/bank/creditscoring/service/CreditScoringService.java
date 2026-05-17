package com.bank.creditscoring.service;

import com.bank.creditscoring.model.ApplicationStatus;
import com.bank.creditscoring.model.CreditApplication;
import com.bank.creditscoring.model.ScoringResult;
import com.bank.creditscoring.repository.CreditApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CreditScoringService {

    private final CreditApplicationRepository repository;
    private final CreditScoringEngine scoringEngine;
    private final XmlReportService xmlReportService;

    public CreditScoringService(CreditApplicationRepository repository,
                                 CreditScoringEngine scoringEngine,
                                 XmlReportService xmlReportService) {
        this.repository = repository;
        this.scoringEngine = scoringEngine;
        this.xmlReportService = xmlReportService;
    }

    @Transactional
    public CreditApplication submitApplication(CreditApplication application) {
        application.setStatus(ApplicationStatus.PENDING);
        return repository.save(application);
    }

    @Transactional
    public CreditApplication scoreApplication(Long applicationId) {
        CreditApplication application = repository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found: " + applicationId));

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException("Application already scored: " + applicationId);
        }

        application.setStatus(ApplicationStatus.SCORING_IN_PROGRESS);
        repository.save(application);

        ScoringResult result = scoringEngine.calculateScore(application);

        application.setCreditScore(result.getScore());
        application.setRiskCategory(result.getRiskCategory());
        application.setStatus(result.getRecommendation());
        application.setScoreExplanation(result.getExplanation());
        application.setScoredAt(result.getCalculatedAt());

        return repository.save(application);
    }

    public Optional<CreditApplication> getApplication(Long id) {
        return repository.findById(id);
    }

    public List<CreditApplication> getApplicationsByApplicant(String applicantId) {
        return repository.findByApplicantId(applicantId);
    }

    public List<CreditApplication> getApplicationsByStatus(ApplicationStatus status) {
        return repository.findByStatus(status);
    }

    public String generateXmlReport(Long applicationId) {
        CreditApplication application = repository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found: " + applicationId));
        return xmlReportService.generateReport(application);
    }

    public Double getAverageCreditScore() {
        return repository.findAverageCreditScore();
    }
}
