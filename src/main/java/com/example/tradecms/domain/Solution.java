package com.example.tradecms.domain;

import com.example.tradecms.domain.Common.PublishStatus;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "solutions")
public class Solution extends BaseEntity {
    public String title;
    public String slug;
    public String coverImage;
    public String sceneIntro;
    public String customerPainPoints;
    public String advantages;
    public String detailHtml;
    public Integer sortOrder = 0;
    @Enumerated(EnumType.STRING)
    public PublishStatus status = PublishStatus.DRAFT;
    @ElementCollection(fetch = FetchType.EAGER)
    public List<Long> relatedProductIds = new ArrayList<>();
    @ElementCollection(fetch = FetchType.EAGER)
    public List<String> galleryImages = new ArrayList<>();
}
