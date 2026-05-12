package com.example.tradecms.controller;

import com.example.tradecms.domain.Common.InquiryStatus;
import com.example.tradecms.domain.Common.ProductStatus;
import com.example.tradecms.domain.Common.PublishStatus;
import com.example.tradecms.repo.InquiryRepository;
import com.example.tradecms.repo.NewsArticleRepository;
import com.example.tradecms.repo.ProductRepository;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {
    private final ProductRepository products;
    private final NewsArticleRepository news;
    private final InquiryRepository inquiries;

    public AdminDashboardController(ProductRepository products, NewsArticleRepository news, InquiryRepository inquiries) {
        this.products = products;
        this.news = news;
        this.inquiries = inquiries;
    }

    @GetMapping
    public Map<String, Object> dashboard() {
        return Map.of(
                "productTotal", products.count(),
                "onShelfProductTotal", products.countByStatus(ProductStatus.ON_SHELF),
                "publishedNewsTotal", news.countByStatus(PublishStatus.PUBLISHED),
                "inquiryTotal", inquiries.count(),
                "pendingInquiryTotal", inquiries.countByStatus(InquiryStatus.PENDING),
                "recentInquiries", inquiries.findTop8ByOrderByCreatedAtDesc()
        );
    }
}
