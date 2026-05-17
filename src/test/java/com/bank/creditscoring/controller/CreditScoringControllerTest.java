package com.bank.creditscoring.controller;

import com.bank.creditscoring.model.ApplicationStatus;
import com.bank.creditscoring.model.CreditApplication;
import com.bank.creditscoring.service.CreditScoringService;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CreditScoringControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CreditScoringService scoringService;

    private final Gson gson = new Gson();

    @Test
    void shouldSubmitCreditApplication() throws Exception {
        String applicationJson = createApplicationJson("APP-001", "Jan Kowalski",
                "120000", "50000", 7, "15000");

        mockMvc.perform(post("/api/v1/credit-scoring/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applicationJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.applicantName", is("Jan Kowalski")))
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.id", notNullValue()));
    }

    @Test
    void shouldScoreApplication() throws Exception {
        // First submit
        CreditApplication app = new CreditApplication();
        app.setApplicantId("APP-002");
        app.setApplicantName("Anna Nowak");
        app.setAnnualIncome(new BigDecimal("95000"));
        app.setRequestedAmount(new BigDecimal("40000"));
        app.setEmploymentYears(5);
        app.setExistingDebt(new BigDecimal("8000"));
        CreditApplication saved = scoringService.submitApplication(app);

        // Then score
        mockMvc.perform(post("/api/v1/credit-scoring/applications/" + saved.getId() + "/score"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creditScore", notNullValue()))
                .andExpect(jsonPath("$.riskCategory", notNullValue()))
                .andExpect(jsonPath("$.scoreExplanation", notNullValue()));
    }

    @Test
    void shouldReturnNotFoundForMissingApplication() throws Exception {
        mockMvc.perform(get("/api/v1/credit-scoring/applications/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidApplication() throws Exception {
        String invalidJson = "{\"applicantId\":\"\",\"requestedAmount\":-100}";

        mockMvc.perform(post("/api/v1/credit-scoring/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGenerateXmlReport() throws Exception {
        CreditApplication app = new CreditApplication();
        app.setApplicantId("APP-003");
        app.setApplicantName("Piotr Wisniewski");
        app.setAnnualIncome(new BigDecimal("110000"));
        app.setRequestedAmount(new BigDecimal("35000"));
        app.setEmploymentYears(8);
        app.setExistingDebt(new BigDecimal("5000"));
        CreditApplication saved = scoringService.submitApplication(app);
        scoringService.scoreApplication(saved.getId());

        mockMvc.perform(get("/api/v1/credit-scoring/applications/" + saved.getId() + "/report")
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk());
    }

    private String createApplicationJson(String applicantId, String name, String income,
                                          String amount, int years, String debt) {
        return String.format(
                "{\"applicantId\":\"%s\",\"applicantName\":\"%s\",\"annualIncome\":%s," +
                "\"requestedAmount\":%s,\"employmentYears\":%d,\"existingDebt\":%s}",
                applicantId, name, income, amount, years, debt);
    }
}
