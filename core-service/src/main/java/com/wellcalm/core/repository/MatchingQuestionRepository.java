package com.wellcalm.core.repository;

import com.wellcalm.common.entity.MatchingQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchingQuestionRepository extends JpaRepository<MatchingQuestion, Long> {

    List<MatchingQuestion> findByIsActiveTrueAndServiceTypeOrderByOrderIndexAsc(String serviceType);

    List<MatchingQuestion> findByIsActiveTrueOrderByServiceTypeAscOrderIndexAsc();
}
