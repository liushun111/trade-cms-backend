package com.example.tradecms.controller;

import com.example.tradecms.domain.Product;
import com.example.tradecms.domain.ProductCategory;
import com.example.tradecms.repo.ProductCategoryRepository;
import com.example.tradecms.repo.ProductRepository;
import com.example.tradecms.service.AuditService;
import com.example.tradecms.service.SlugService;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/catalog")
public class AdminCatalogController {
    private final ProductRepository products;
    private final ProductCategoryRepository categories;
    private final SlugService slugs;
    private final AuditService audit;

    public AdminCatalogController(ProductRepository products, ProductCategoryRepository categories, SlugService slugs, AuditService audit) {
        this.products = products;
        this.categories = categories;
        this.slugs = slugs;
        this.audit = audit;
    }

    @GetMapping("/products")
    public Object products(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return products.findAll(PageRequest.of(page, size, Sort.by("sortOrder").ascending().and(Sort.by("updatedAt").descending())));
    }

    @GetMapping("/products/{id}")
    public Product product(@PathVariable Long id) {
        return products.findById(id).orElseThrow();
    }

    @PostMapping("/products")
    @PreAuthorize("!hasRole('READONLY')")
    public Product createProduct(@RequestBody Product product) {
        if (product.slug == null || product.slug.isBlank()) product.slug = slugs.from(product.name);
        Product saved = products.save(product);
        audit.record("CREATE", "Product", saved.id);
        return saved;
    }

    @PutMapping("/products/{id}")
    @PreAuthorize("!hasRole('READONLY')")
    public Product updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.id = id;
        if (product.slug == null || product.slug.isBlank()) product.slug = slugs.from(product.name);
        Product saved = products.save(product);
        audit.record("UPDATE", "Product", id);
        return saved;
    }

    @PatchMapping("/products/{id}/status")
    @PreAuthorize("!hasRole('READONLY')")
    public Product updateProductStatus(@PathVariable Long id, @RequestBody Product patch) {
        Product product = products.findById(id).orElseThrow();
        product.status = patch.status;
        audit.record("STATUS", "Product", id);
        return products.save(product);
    }

    @DeleteMapping("/products/{id}")
    @PreAuthorize("!hasRole('READONLY')")
    public Map<String, Boolean> deleteProduct(@PathVariable Long id) {
        products.deleteById(id);
        audit.record("DELETE", "Product", id);
        return Map.of("deleted", true);
    }

    @GetMapping("/categories")
    public Object categories() {
        return categories.findAll(Sort.by("sortOrder").ascending().and(Sort.by("updatedAt").descending()));
    }

    @PostMapping("/categories")
    @PreAuthorize("!hasRole('READONLY')")
    public ProductCategory createCategory(@RequestBody ProductCategory category) {
        if (category.slug == null || category.slug.isBlank()) category.slug = slugs.from(category.name);
        ProductCategory saved = categories.save(category);
        audit.record("CREATE", "ProductCategory", saved.id);
        return saved;
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("!hasRole('READONLY')")
    public ProductCategory updateCategory(@PathVariable Long id, @RequestBody ProductCategory category) {
        category.id = id;
        if (category.slug == null || category.slug.isBlank()) category.slug = slugs.from(category.name);
        audit.record("UPDATE", "ProductCategory", id);
        return categories.save(category);
    }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize("!hasRole('READONLY')")
    public Map<String, Boolean> deleteCategory(@PathVariable Long id) {
        categories.deleteById(id);
        audit.record("DELETE", "ProductCategory", id);
        return Map.of("deleted", true);
    }
}
