package com.wellcalm.admin.repository;

import com.wellcalm.common.entity.UserSessionCredit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserSessionCreditRepository extends JpaRepository<UserSessionCredit, Long> {
    Optional<UserSessionCredit> findByUserId(Long userId);
}
