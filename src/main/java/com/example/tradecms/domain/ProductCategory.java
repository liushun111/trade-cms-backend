package com.example.tradecms.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "product_categories")
public class ProductCategory extends BaseEntity {
    public String name;
    public String slug;
    public String description;
    public Integer sortOrder = 0;
    public boolean enabled = true;
}
