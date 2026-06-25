package com.wellcalm.cms.repository;

import com.wellcalm.cms.entity.CmsPage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CmsPageRepository extends JpaRepository<CmsPage, Long> {
    Optional<CmsPage> findBySlug(String slug);
    List<CmsPage> findAllByOrderByCreatedAtDesc();
    boolean existsBySlug(String slug);
}
