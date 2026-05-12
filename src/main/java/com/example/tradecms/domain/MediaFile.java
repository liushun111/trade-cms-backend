package com.example.tradecms.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "media_files")
public class MediaFile extends BaseEntity {
    public String originalName;
    public String storedName;
    public String url;
    public String contentType;
    public Long size;
    public String usageType;
}
