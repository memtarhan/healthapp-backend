package com.wellcalm.core.repository;

import com.wellcalm.common.entity.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {

    Optional<Blog> findBySlug(String slug);

    Page<Blog> findByPublishedTrueOrderByPublishedAtDesc(Pageable pageable);

    List<Blog> findByPublishedTrueOrderByPublishedAtDesc();

    Page<Blog> findByPublishedTrueAndCategoryOrderByPublishedAtDesc(String category, Pageable pageable);

    List<Blog> findByPublishedTrueAndCategoryOrderByPublishedAtDesc(String category);

    @Query("SELECT DISTINCT t FROM Blog b JOIN b.tags t WHERE b.published = true")
    List<String> findAllDistinctTags();

    @Query("SELECT b FROM Blog b JOIN b.tags t WHERE t IN :tags AND b.published = true ORDER BY b.publishedAt DESC")
    List<Blog> findByTagsContaining(@Param("tags") List<String> tags);
}
