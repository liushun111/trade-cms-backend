package com.example.tradecms.domain;

import com.example.tradecms.domain.Common.PageType;
import com.example.tradecms.domain.Common.PublishStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "content_pages")
public class ContentPage extends BaseEntity {
    @Enumerated(EnumType.STRING)
    public PageType type;
    public String title;
    public String summary;
    public String contentHtml;
    public String coverImage;
    public boolean enabled = true;
    public String seoTitle;
    public String seoKeywords;
    public String seoDescription;
    @Enumerated(EnumType.STRING)
    public PublishStatus status = PublishStatus.DRAFT;
}
