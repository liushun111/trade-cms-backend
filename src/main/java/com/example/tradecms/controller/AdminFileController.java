package com.example.tradecms.controller;

import com.example.tradecms.repo.MediaFileRepository;
import com.example.tradecms.service.FileStorageService;
import java.io.IOException;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/files")
public class AdminFileController {
    private final FileStorageService storage;
    private final MediaFileRepository mediaFiles;

    public AdminFileController(FileStorageService storage, MediaFileRepository mediaFiles) {
        this.storage = storage;
        this.mediaFiles = mediaFiles;
    }

    @GetMapping
    public Object list() {
        return mediaFiles.findAll(Sort.by("createdAt").descending());
    }

    @PostMapping
    @PreAuthorize("!hasRole('READONLY')")
    public Object upload(@RequestParam MultipartFile file, @RequestParam(defaultValue = "general") String usageType) throws IOException {
        return storage.store(file, usageType);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("!hasRole('READONLY')")
    public Map<String, Boolean> delete(@PathVariable Long id) {
        mediaFiles.deleteById(id);
        return Map.of("deleted", true);
    }
}
