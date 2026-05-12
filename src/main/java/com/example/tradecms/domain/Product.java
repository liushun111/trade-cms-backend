package com.example.tradecms.domain;

import com.example.tradecms.domain.Common.ProductStatus;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "products")
public class Product extends BaseEntity {
    public String name;
    public String slug;
    public String summary;
    public String detailHtml;
    public String application;
    public String packaging;
    public String seoTitle;
    public String seoKeywords;
    public String seoDescription;
    public boolean recommended = false;
    public Integer sortOrder = 0;
    @Enumerated(EnumType.STRING)
    public ProductStatus status = ProductStatus.OFF_SHELF;

    @ManyToOne
    @JoinColumn(name = "category_id")
    public ProductCategory category;

    @ElementCollection(fetch = FetchType.EAGER)
    public List<String> images = new ArrayList<>();
    @ElementCollection(fetch = FetchType.EAGER)
    public Map<String, String> parameters = new LinkedHashMap<>();
    @ElementCollection(fetch = FetchType.EAGER)
    public List<String> features = new ArrayList<>();
}
