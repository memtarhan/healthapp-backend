package com.wellcalm.report.repository;

import com.wellcalm.common.entity.UserSessionCredit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface UserSessionCreditRepository extends JpaRepository<UserSessionCredit, Long> {

    @Query("SELECT COALESCE(SUM(c.clinicalPsychologistSessions + c.psychologicalCounselorSessions + c.dietitianSessions + c.physiotherapistSessions), 0) FROM UserSessionCredit c")
    long sumAllRemainingCredits();

    @Query("SELECT COALESCE(SUM(c.totalSessionsUsed), 0) FROM UserSessionCredit c")
    long sumAllUsedCredits();

    @Query("SELECT COALESCE(SUM(c.totalSessionsPurchased), 0) FROM UserSessionCredit c")
    long sumAllPurchasedCredits();

    @Query("SELECT COUNT(c) FROM UserSessionCredit c WHERE (c.clinicalPsychologistSessions + c.psychologicalCounselorSessions + c.dietitianSessions + c.physiotherapistSessions) > 0")
    long countUsersWithActiveCredits();
}
