package com.example.tradecms.controller;

import com.example.tradecms.domain.ContentPage;
import com.example.tradecms.domain.NewsArticle;
import com.example.tradecms.domain.Solution;
import com.example.tradecms.repo.ContentPageRepository;
import com.example.tradecms.repo.NewsArticleRepository;
import com.example.tradecms.repo.SolutionRepository;
import com.example.tradecms.service.AuditService;
import com.example.tradecms.service.SlugService;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/content")
public class AdminContentController {
    private final ContentPageRepository pages;
    private final SolutionRepository solutions;
    private final NewsArticleRepository news;
    private final SlugService slugs;
    private final AuditService audit;

    public AdminContentController(ContentPageRepository pages, SolutionRepository solutions,
                                  NewsArticleRepository news, SlugService slugs, AuditService audit) {
        this.pages = pages;
        this.solutions = solutions;
        this.news = news;
        this.slugs = slugs;
        this.audit = audit;
    }

    @GetMapping("/pages")
    public Object pages() {
        return pages.findAll(Sort.by("type"));
    }

    @PutMapping("/pages/{id}")
    @PreAuthorize("!hasRole('READONLY')")
    public ContentPage updatePage(@PathVariable Long id, @RequestBody ContentPage page) {
        page.id = id;
        audit.record("UPDATE", "ContentPage", id);
        return pages.save(page);
    }

    @PostMapping("/pages")
    @PreAuthorize("!hasRole('READONLY')")
    public ContentPage createPage(@RequestBody ContentPage page) {
        ContentPage saved = pages.save(page);
        audit.record("CREATE", "ContentPage", saved.id);
        return saved;
    }

    @GetMapping("/solutions")
    public Object solutions(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return solutions.findAll(PageRequest.of(page, size, Sort.by("sortOrder").ascending().and(Sort.by("updatedAt").descending())));
    }

    @PostMapping("/solutions")
    @PreAuthorize("!hasRole('READONLY')")
    public Solution createSolution(@RequestBody Solution solution) {
        if (solution.slug == null || solution.slug.isBlank()) solution.slug = slugs.from(solution.title);
        Solution saved = solutions.save(solution);
        audit.record("CREATE", "Solution", saved.id);
        return saved;
    }

    @PutMapping("/solutions/{id}")
    @PreAuthorize("!hasRole('READONLY')")
    public Solution updateSolution(@PathVariable Long id, @RequestBody Solution solution) {
        solution.id = id;
        if (solution.slug == null || solution.slug.isBlank()) solution.slug = slugs.from(solution.title);
        audit.record("UPDATE", "Solution", id);
        return solutions.save(solution);
    }

    @DeleteMapping("/solutions/{id}")
    @PreAuthorize("!hasRole('READONLY')")
    public Map<String, Boolean> deleteSolution(@PathVariable Long id) {
        solutions.deleteById(id);
        audit.record("DELETE", "Solution", id);
        return Map.of("deleted", true);
    }

    @GetMapping("/news")
    public Object news(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return news.findAll(PageRequest.of(page, size, Sort.by("publishedAt").descending().and(Sort.by("updatedAt").descending())));
    }

    @PostMapping("/news")
    @PreAuthorize("!hasRole('READONLY')")
    public NewsArticle createNews(@RequestBody NewsArticle article) {
        if (article.slug == null || article.slug.isBlank()) article.slug = slugs.from(article.title);
        NewsArticle saved = news.save(article);
        audit.record("CREATE", "NewsArticle", saved.id);
        return saved;
    }

    @PutMapping("/news/{id}")
    @PreAuthorize("!hasRole('READONLY')")
    public NewsArticle updateNews(@PathVariable Long id, @RequestBody NewsArticle article) {
        article.id = id;
        if (article.slug == null || article.slug.isBlank()) article.slug = slugs.from(article.title);
        audit.record("UPDATE", "NewsArticle", id);
        return news.save(article);
    }

    @DeleteMapping("/news/{id}")
    @PreAuthorize("!hasRole('READONLY')")
    public Map<String, Boolean> deleteNews(@PathVariable Long id) {
        news.deleteById(id);
        audit.record("DELETE", "NewsArticle", id);
        return Map.of("deleted", true);
    }
}
