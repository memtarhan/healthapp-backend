package com.wellcalm.cms.repository;

import com.wellcalm.cms.entity.CmsSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CmsSectionRepository extends JpaRepository<CmsSection, Long> {
    Optional<CmsSection> findBySectionKey(String sectionKey);
    boolean existsBySectionKey(String sectionKey);
}
