package com.bank.creditscoring.service;

import com.bank.creditscoring.model.CreditApplication;
import org.springframework.stereotype.Service;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.StringWriter;
import java.math.BigDecimal;

/**
 * Generates XML reports for credit scoring decisions.
 * Uses JAXB (jakarta.xml.bind) for XML marshalling.
 *
 * NOTE: This service uses the Jakarta XML Binding API (jakarta.xml.bind),
 * migrated from the legacy javax.xml.bind namespace as part of the
 * Java 17 / Spring Boot 3.x upgrade.
 */
@Service
public class XmlReportService {

    public String generateReport(CreditApplication application) {
        try {
            CreditReport report = new CreditReport();
            report.setApplicationId(application.getId());
            report.setApplicantId(application.getApplicantId());
            report.setApplicantName(application.getApplicantName());
            report.setRequestedAmount(application.getRequestedAmount());
            report.setCreditScore(application.getCreditScore());
            report.setRiskCategory(application.getRiskCategory());
            report.setStatus(application.getStatus() != null ? application.getStatus().name() : "UNKNOWN");
            report.setExplanation(application.getScoreExplanation());

            JAXBContext context = JAXBContext.newInstance(CreditReport.class);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");

            StringWriter writer = new StringWriter();
            marshaller.marshal(report, writer);
            return writer.toString();

        } catch (JAXBException e) {
            throw new RuntimeException("Failed to generate XML report for application " + application.getId(), e);
        }
    }

    @XmlRootElement(name = "CreditScoringReport")
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class CreditReport {

        @XmlElement(name = "ApplicationId")
        private Long applicationId;

        @XmlElement(name = "ApplicantId")
        private String applicantId;

        @XmlElement(name = "ApplicantName")
        private String applicantName;

        @XmlElement(name = "RequestedAmount")
        private BigDecimal requestedAmount;

        @XmlElement(name = "CreditScore")
        private Integer creditScore;

        @XmlElement(name = "RiskCategory")
        private String riskCategory;

        @XmlElement(name = "Status")
        private String status;

        @XmlElement(name = "Explanation")
        private String explanation;

        // Getters and setters for JAXB

        public Long getApplicationId() { return applicationId; }
        public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }

        public String getApplicantId() { return applicantId; }
        public void setApplicantId(String applicantId) { this.applicantId = applicantId; }

        public String getApplicantName() { return applicantName; }
        public void setApplicantName(String applicantName) { this.applicantName = applicantName; }

        public BigDecimal getRequestedAmount() { return requestedAmount; }
        public void setRequestedAmount(BigDecimal requestedAmount) { this.requestedAmount = requestedAmount; }

        public Integer getCreditScore() { return creditScore; }
        public void setCreditScore(Integer creditScore) { this.creditScore = creditScore; }

        public String getRiskCategory() { return riskCategory; }
        public void setRiskCategory(String riskCategory) { this.riskCategory = riskCategory; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }
    }
}
