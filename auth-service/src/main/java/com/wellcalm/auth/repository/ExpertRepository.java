package com.wellcalm.auth.repository;

import com.wellcalm.common.entity.Expert;
import com.wellcalm.common.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExpertRepository extends JpaRepository<Expert, Long> {
    Optional<Expert> findByUser(User user);
}
