package com.bank.creditscoring.service;

import com.bank.creditscoring.model.ApplicationStatus;
import com.bank.creditscoring.model.CreditApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XmlReportServiceTest {

    private XmlReportService xmlReportService;

    @BeforeEach
    void setUp() {
        xmlReportService = new XmlReportService();
    }

    @Test
    void shouldGenerateValidXmlReport() {
        CreditApplication application = new CreditApplication();
        application.setId(1L);
        application.setApplicantId("TEST-001");
        application.setApplicantName("Test User");
        application.setRequestedAmount(new BigDecimal("50000"));
        application.setCreditScore(720);
        application.setRiskCategory("LOW_RISK");
        application.setStatus(ApplicationStatus.APPROVED);
        application.setScoreExplanation("Strong application with good income and low debt.");

        String xml = xmlReportService.generateReport(application);

        assertNotNull(xml);
        assertTrue(xml.contains("<?xml version=\"1.0\" encoding=\"UTF-8\""));
        assertTrue(xml.contains("<CreditScoringReport>"));
        assertTrue(xml.contains("<ApplicantName>Test User</ApplicantName>"));
        assertTrue(xml.contains("<CreditScore>720</CreditScore>"));
        assertTrue(xml.contains("<RiskCategory>LOW_RISK</RiskCategory>"));
        assertTrue(xml.contains("<Status>APPROVED</Status>"));
    }

    @Test
    void shouldHandleNullFields() {
        CreditApplication application = new CreditApplication();
        application.setId(2L);
        application.setApplicantId("TEST-002");
        application.setApplicantName("Partial Data");
        application.setRequestedAmount(new BigDecimal("30000"));

        String xml = xmlReportService.generateReport(application);

        assertNotNull(xml);
        assertTrue(xml.contains("<CreditScoringReport>"));
        assertTrue(xml.contains("<ApplicantName>Partial Data</ApplicantName>"));
    }
}
