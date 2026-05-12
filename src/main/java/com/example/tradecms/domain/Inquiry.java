package com.example.tradecms.domain;

import com.example.tradecms.domain.Common.InquiryStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "inquiries")
public class Inquiry extends BaseEntity {
    public String name;
    public String email;
    public String company;
    public String countryRegion;
    public String productInterested;
    public String message;
    public String attachmentUrl;
    public String followNote;
    @Enumerated(EnumType.STRING)
    public InquiryStatus status = InquiryStatus.PENDING;
}
