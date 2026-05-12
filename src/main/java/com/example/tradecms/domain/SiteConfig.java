package com.example.tradecms.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "site_configs")
public class SiteConfig extends BaseEntity {
    public String siteName;
    public String logoUrl;
    public String faviconUrl;
    public String companyEmail;
    public String companyPhone;
    public String companyAddress;
    public String socialLinksJson;
    public String seoTitle;
    public String seoKeywords;
    public String seoDescription;
    public String inquiryReceiverEmail;
}
