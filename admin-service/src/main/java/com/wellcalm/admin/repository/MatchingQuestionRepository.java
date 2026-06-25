package com.wellcalm.admin.repository;

import com.wellcalm.common.entity.MatchingQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchingQuestionRepository extends JpaRepository<MatchingQuestion, Long> {

    List<MatchingQuestion> findAllByOrderByServiceTypeAscOrderIndexAsc();

    List<MatchingQuestion> findByServiceTypeOrderByOrderIndexAsc(String serviceType);
}
