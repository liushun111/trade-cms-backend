package com.example.tradecms.controller;

import com.example.tradecms.domain.Common.PageType;
import com.example.tradecms.domain.Common.ProductStatus;
import com.example.tradecms.domain.Common.PublishStatus;
import com.example.tradecms.domain.Inquiry;
import com.example.tradecms.repo.ContentPageRepository;
import com.example.tradecms.repo.InquiryRepository;
import com.example.tradecms.repo.NewsArticleRepository;
import com.example.tradecms.repo.ProductCategoryRepository;
import com.example.tradecms.repo.ProductRepository;
import com.example.tradecms.repo.SiteConfigRepository;
import com.example.tradecms.repo.SolutionRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final ProductRepository products;
    private final ProductCategoryRepository categories;
    private final NewsArticleRepository news;
    private final SolutionRepository solutions;
    private final ContentPageRepository pages;
    private final InquiryRepository inquiries;
    private final SiteConfigRepository siteConfigs;

    public PublicController(ProductRepository products, ProductCategoryRepository categories,
                            NewsArticleRepository news, SolutionRepository solutions,
                            ContentPageRepository pages, InquiryRepository inquiries,
                            SiteConfigRepository siteConfigs) {
        this.products = products;
        this.categories = categories;
        this.news = news;
        this.solutions = solutions;
        this.pages = pages;
        this.inquiries = inquiries;
        this.siteConfigs = siteConfigs;
    }

    @GetMapping("/home")
    public Map<String, Object> home() {
        return Map.of(
                "siteConfig", siteConfigs.findAll().stream().findFirst().orElse(null),
                "home", pages.findByType(PageType.HOME).orElse(null),
                "recommendedProducts", products.findTop8ByStatusAndRecommendedTrueOrderBySortOrderAscUpdatedAtDesc(ProductStatus.ON_SHELF),
                "solutions", solutions.findByStatusOrderBySortOrderAscUpdatedAtDesc(PublishStatus.PUBLISHED, PageRequest.of(0, 6)).getContent(),
                "latestNews", news.findByStatusOrderByPublishedAtDesc(PublishStatus.PUBLISHED, PageRequest.of(0, 6)).getContent()
        );
    }

    @GetMapping("/site-config")
    public Object siteConfig() {
        return siteConfigs.findAll().stream().findFirst().orElse(null);
    }

    @GetMapping("/pages/{type}")
    public Object page(@PathVariable PageType type) {
        return pages.findByType(type).orElseThrow();
    }

    @GetMapping("/product-categories")
    public Object productCategories() {
        return categories.findByEnabledTrueOrderBySortOrderAscUpdatedAtDesc();
    }

    @GetMapping("/products")
    public Object productList(@RequestParam(defaultValue = "") String q,
                              @RequestParam(required = false) Long categoryId,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "12") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("sortOrder").ascending().and(Sort.by("updatedAt").descending()));
        if (categoryId != null) {
            return products.findByStatusAndCategory_IdAndNameContainingIgnoreCase(ProductStatus.ON_SHELF, categoryId, q, pageable);
        }
        return products.findByStatusAndNameContainingIgnoreCase(ProductStatus.ON_SHELF, q, pageable);
    }

    @GetMapping("/products/{slug}")
    public Object productDetail(@PathVariable String slug) {
        return products.findBySlug(slug).filter(p -> p.status == ProductStatus.ON_SHELF).orElseThrow();
    }

    @GetMapping("/solutions")
    public Object solutionList(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "12") int size) {
        return solutions.findByStatusOrderBySortOrderAscUpdatedAtDesc(PublishStatus.PUBLISHED, PageRequest.of(page, size));
    }

    @GetMapping("/solutions/{slug}")
    public Object solutionDetail(@PathVariable String slug) {
        return solutions.findBySlug(slug).filter(s -> s.status == PublishStatus.PUBLISHED).orElseThrow();
    }

    @GetMapping("/news")
    public Object newsList(@RequestParam(required = false) String category,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size);
        if (category == null || category.isBlank()) {
            return news.findByStatusOrderByPublishedAtDesc(PublishStatus.PUBLISHED, pageable);
        }
        return news.findByStatusAndCategoryOrderByPublishedAtDesc(PublishStatus.PUBLISHED, category, pageable);
    }

    @GetMapping("/news/{slug}")
    public Object newsDetail(@PathVariable String slug) {
        var article = news.findBySlug(slug).filter(n -> n.status == PublishStatus.PUBLISHED).orElseThrow();
        article.viewCount = article.viewCount + 1;
        return news.save(article);
    }

    @PostMapping("/inquiries")
    public Object createInquiry(@Valid @RequestBody InquiryRequest request) {
        Inquiry inquiry = new Inquiry();
        inquiry.name = request.name();
        inquiry.email = request.email();
        inquiry.company = request.company();
        inquiry.countryRegion = request.countryRegion();
        inquiry.productInterested = request.productInterested();
        inquiry.message = request.message();
        inquiry.attachmentUrl = request.attachmentUrl();
        return inquiries.save(inquiry);
    }

    public record InquiryRequest(@NotBlank String name, @Email @NotBlank String email, String company,
                                 String countryRegion, String productInterested, @NotBlank String message,
                                 String attachmentUrl) {}
}
