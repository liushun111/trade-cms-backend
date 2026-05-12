package com.example.tradecms.domain;

import com.example.tradecms.domain.Common.PublishStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "news_articles")
public class NewsArticle extends BaseEntity {
    public String title;
    public String slug;
    public String category;
    public String coverImage;
    public String summary;
    public String contentHtml;
    public Instant publishedAt;
    public Long viewCount = 0L;
    public String seoTitle;
    public String seoKeywords;
    public String seoDescription;
    @Enumerated(EnumType.STRING)
    public PublishStatus status = PublishStatus.DRAFT;
}
