package com.wellcalm.cms.repository;

import com.wellcalm.cms.entity.CmsVideo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CmsVideoRepository extends JpaRepository<CmsVideo, Long> {
    List<CmsVideo> findByPublishedTrueOrderBySortOrderAscCreatedAtDesc();
    List<CmsVideo> findByCategoryAndPublishedTrueOrderBySortOrderAscCreatedAtDesc(String category);
    List<CmsVideo> findAllByOrderBySortOrderAscCreatedAtDesc();
    List<CmsVideo> findByCategoryOrderBySortOrderAscCreatedAtDesc(String category);
}
