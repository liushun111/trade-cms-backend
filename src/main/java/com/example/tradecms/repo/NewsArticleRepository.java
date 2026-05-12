package com.example.tradecms.repo;

import com.example.tradecms.domain.Common.PublishStatus;
import com.example.tradecms.domain.NewsArticle;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewsArticleRepository extends JpaRepository<NewsArticle, Long> {
    Page<NewsArticle> findByStatusOrderByPublishedAtDesc(PublishStatus status, Pageable pageable);
    Page<NewsArticle> findByStatusAndCategoryOrderByPublishedAtDesc(PublishStatus status, String category, Pageable pageable);
    Optional<NewsArticle> findBySlug(String slug);
    long countByStatus(PublishStatus status);
}
