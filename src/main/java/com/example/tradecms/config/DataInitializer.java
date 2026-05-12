package com.example.tradecms.config;

import com.example.tradecms.domain.AdminUser;
import com.example.tradecms.domain.Common.PageType;
import com.example.tradecms.domain.Common.ProductStatus;
import com.example.tradecms.domain.Common.PublishStatus;
import com.example.tradecms.domain.ContentPage;
import com.example.tradecms.domain.NewsArticle;
import com.example.tradecms.domain.Product;
import com.example.tradecms.domain.ProductCategory;
import com.example.tradecms.domain.Role;
import com.example.tradecms.domain.SiteConfig;
import com.example.tradecms.domain.Solution;
import com.example.tradecms.repo.AdminUserRepository;
import com.example.tradecms.repo.ContentPageRepository;
import com.example.tradecms.repo.NewsArticleRepository;
import com.example.tradecms.repo.ProductCategoryRepository;
import com.example.tradecms.repo.ProductRepository;
import com.example.tradecms.repo.RoleRepository;
import com.example.tradecms.repo.SiteConfigRepository;
import com.example.tradecms.repo.SolutionRepository;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roles;
    private final AdminUserRepository users;
    private final ProductCategoryRepository categories;
    private final ProductRepository products;
    private final ContentPageRepository pages;
    private final NewsArticleRepository news;
    private final SolutionRepository solutions;
    private final SiteConfigRepository siteConfigs;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roles, AdminUserRepository users, ProductCategoryRepository categories,
                           ProductRepository products, ContentPageRepository pages, NewsArticleRepository news,
                           SolutionRepository solutions, SiteConfigRepository siteConfigs,
                           PasswordEncoder passwordEncoder) {
        this.roles = roles;
        this.users = users;
        this.categories = categories;
        this.products = products;
        this.pages = pages;
        this.news = news;
        this.solutions = solutions;
        this.siteConfigs = siteConfigs;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role superAdmin = role("SUPER_ADMIN", "超级管理员", "全部权限", Set.of("*"));
        role("OPERATOR", "运营人员", "产品、新闻、页面和解决方案管理", Set.of("catalog:*", "content:*", "file:*"));
        role("SALES", "销售人员", "询盘查看和跟进", Set.of("inquiry:view", "inquiry:update"));
        role("READONLY", "只读人员", "只读访问后台数据", Set.of("view:*"));

        if (!users.existsByUsername("admin")) {
            AdminUser admin = new AdminUser();
            admin.username = "admin";
            admin.realName = "System Administrator";
            admin.email = "admin@example.com";
            admin.enabled = true;
            admin.passwordHash = passwordEncoder.encode("admin123");
            admin.roles = new LinkedHashSet<>(List.of(superAdmin));
            users.save(admin);
        }

        if (siteConfigs.count() == 0) {
            SiteConfig config = new SiteConfig();
            config.siteName = "Global Trade Co.";
            config.companyEmail = "sales@example.com";
            config.companyPhone = "+1 555 0100";
            config.companyAddress = "Industrial Park, Global City";
            config.seoTitle = "Global Trade Co. - OEM/ODM Export Supplier";
            config.seoKeywords = "OEM, ODM, export, manufacturing";
            config.seoDescription = "Professional foreign trade company website CMS.";
            config.inquiryReceiverEmail = "sales@example.com";
            config.socialLinksJson = "{\"linkedin\":\"https://linkedin.com/company/example\"}";
            siteConfigs.save(config);
        }

        if (pages.count() == 0) {
            page(PageType.HOME, "Reliable OEM/ODM Export Partner", "Quality products and fast delivery for global buyers.");
            page(PageType.ABOUT, "About Global Trade Co.", "Factory capability, export experience and quality certifications.");
            page(PageType.CONTACT, "Contact Us", "Send us your requirements and our sales team will reply quickly.");
            page(PageType.ADVANTAGE, "Our Advantages", "OEM/ODM, strict QC, flexible MOQ and stable lead time.");
            page(PageType.CERTIFICATION, "Certifications", "ISO, CE and customer audit ready documents.");
            page(PageType.CUSTOMER, "Customers", "Long-term cooperation with buyers from multiple markets.");
        }

        if (categories.count() == 0) {
            ProductCategory category = new ProductCategory();
            category.name = "Featured Products";
            category.slug = "featured-products";
            category.description = "Main product line for overseas buyers.";
            category.sortOrder = 1;
            categories.save(category);

            Product product = new Product();
            product.name = "OEM Industrial Component";
            product.slug = "oem-industrial-component";
            product.category = category;
            product.summary = "Customizable industrial component for export markets.";
            product.detailHtml = "<p>Supports OEM/ODM customization, stable quality and export packaging.</p>";
            product.application = "Machinery, construction and industrial equipment.";
            product.packaging = "Carton or pallet, customized marks supported.";
            product.recommended = true;
            product.sortOrder = 1;
            product.status = ProductStatus.ON_SHELF;
            product.parameters.put("Material", "Customizable");
            product.parameters.put("MOQ", "Negotiable");
            product.features.add("OEM/ODM support");
            product.features.add("Export packaging");
            products.save(product);
        }

        if (news.count() == 0) {
            NewsArticle article = new NewsArticle();
            article.title = "Global Trade Co. Launches New Export Website";
            article.slug = "new-export-website";
            article.category = "Company News";
            article.summary = "A faster product browsing and inquiry experience for global customers.";
            article.contentHtml = "<p>Our new website helps customers browse products and submit inquiries more efficiently.</p>";
            article.publishedAt = Instant.now();
            article.status = PublishStatus.PUBLISHED;
            news.save(article);
        }

        if (solutions.count() == 0) {
            Solution solution = new Solution();
            solution.title = "OEM Manufacturing Solution";
            solution.slug = "oem-manufacturing-solution";
            solution.sceneIntro = "For buyers needing stable supply and custom product specifications.";
            solution.customerPainPoints = "Unstable quality, slow response and unclear delivery schedule.";
            solution.advantages = "Dedicated sales follow-up, QC checkpoints and export-ready packing.";
            solution.detailHtml = "<p>We provide product selection, sampling, production and shipment support.</p>";
            solution.sortOrder = 1;
            solution.status = PublishStatus.PUBLISHED;
            solutions.save(solution);
        }
    }

    private Role role(String code, String name, String description, Set<String> permissions) {
        return roles.findByCode(code).orElseGet(() -> {
            Role role = new Role();
            role.code = code;
            role.name = name;
            role.description = description;
            role.permissions = new LinkedHashSet<>(permissions);
            return roles.save(role);
        });
    }

    private void page(PageType type, String title, String summary) {
        ContentPage page = new ContentPage();
        page.type = type;
        page.title = title;
        page.summary = summary;
        page.contentHtml = "<p>" + summary + "</p>";
        page.status = PublishStatus.PUBLISHED;
        pages.save(page);
    }
}
