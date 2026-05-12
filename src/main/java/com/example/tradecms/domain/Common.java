package com.example.tradecms.domain;

public final class Common {
    private Common() {}

    public enum PublishStatus { DRAFT, PUBLISHED, OFFLINE }
    public enum ProductStatus { ON_SHELF, OFF_SHELF }
    public enum InquiryStatus { PENDING, FOLLOWING, COMPLETED, INVALID }
    public enum PageType { HOME, ABOUT, CONTACT, ADVANTAGE, CERTIFICATION, CUSTOMER }
}
