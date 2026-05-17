package com.bank.creditscoring.repository;

import com.bank.creditscoring.model.ApplicationStatus;
import com.bank.creditscoring.model.CreditApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreditApplicationRepository extends JpaRepository<CreditApplication, Long> {

    List<CreditApplication> findByApplicantId(String applicantId);

    List<CreditApplication> findByStatus(ApplicationStatus status);

    @Query("SELECT ca FROM CreditApplication ca WHERE ca.applicantId = :applicantId AND ca.status = :status")
    List<CreditApplication> findByApplicantIdAndStatus(
            @Param("applicantId") String applicantId,
            @Param("status") ApplicationStatus status);

    @Query("SELECT AVG(ca.creditScore) FROM CreditApplication ca WHERE ca.creditScore IS NOT NULL")
    Double findAverageCreditScore();
}
