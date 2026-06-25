package com.wellcalm.cms.repository;

import com.wellcalm.cms.entity.CmsTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CmsTestRepository extends JpaRepository<CmsTest, Long> {
    Optional<CmsTest> findBySlug(String slug);
    List<CmsTest> findByPublishedTrueOrderBySortOrderAscCreatedAtDesc();
    List<CmsTest> findByCategoryAndPublishedTrueOrderBySortOrderAscCreatedAtDesc(String category);
    List<CmsTest> findAllByOrderBySortOrderAscCreatedAtDesc();
    boolean existsBySlug(String slug);
}
