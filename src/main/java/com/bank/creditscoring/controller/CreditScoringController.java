package com.bank.creditscoring.controller;

import com.bank.creditscoring.model.ApplicationStatus;
import com.bank.creditscoring.model.CreditApplication;
import com.bank.creditscoring.service.CreditScoringService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/credit-scoring")
public class CreditScoringController {

    private final CreditScoringService scoringService;

    public CreditScoringController(CreditScoringService scoringService) {
        this.scoringService = scoringService;
    }

    @PostMapping("/applications")
    public ResponseEntity<CreditApplication> submitApplication(@Valid @RequestBody CreditApplication application) {
        CreditApplication saved = scoringService.submitApplication(application);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/applications/{id}/score")
    public ResponseEntity<CreditApplication> scoreApplication(@PathVariable Long id) {
        CreditApplication scored = scoringService.scoreApplication(id);
        return ResponseEntity.ok(scored);
    }

    @GetMapping("/applications/{id}")
    public ResponseEntity<CreditApplication> getApplication(@PathVariable Long id) {
        return scoringService.getApplication(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/applications")
    public ResponseEntity<List<CreditApplication>> getApplicationsByApplicant(
            @RequestParam String applicantId) {
        List<CreditApplication> applications = scoringService.getApplicationsByApplicant(applicantId);
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/applications/status/{status}")
    public ResponseEntity<List<CreditApplication>> getApplicationsByStatus(
            @PathVariable ApplicationStatus status) {
        List<CreditApplication> applications = scoringService.getApplicationsByStatus(status);
        return ResponseEntity.ok(applications);
    }

    @GetMapping(value = "/applications/{id}/report", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> getXmlReport(@PathVariable Long id) {
        String xmlReport = scoringService.generateXmlReport(id);
        return ResponseEntity.ok(xmlReport);
    }

    @GetMapping("/statistics/average-score")
    public ResponseEntity<Double> getAverageCreditScore() {
        Double average = scoringService.getAverageCreditScore();
        return ResponseEntity.ok(average != null ? average : 0.0);
    }
}
