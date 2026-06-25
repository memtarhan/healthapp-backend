package com.wellcalm.core.repository;

import com.wellcalm.common.entity.UserSessionCredit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public interface UserSessionCreditRepository extends JpaRepository<UserSessionCredit, Long> {
    Optional<UserSessionCredit> findByPatientId(Long patientId);
    Optional<UserSessionCredit> findByUserId(Long userId);
}
