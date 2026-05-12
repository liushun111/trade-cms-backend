package com.example.tradecms.service;

import com.example.tradecms.domain.MediaFile;
import com.example.tradecms.repo.MediaFileRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {
    private static final Set<String> ALLOWED = Set.of("jpg", "jpeg", "png", "webp", "svg", "pdf", "doc", "docx", "xls", "xlsx");
    private final Path uploadDir;
    private final String publicBaseUrl;
    private final MediaFileRepository mediaFiles;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir,
                              @Value("${app.public-base-url}") String publicBaseUrl,
                              MediaFileRepository mediaFiles) {
        this.uploadDir = Path.of(uploadDir);
        this.publicBaseUrl = publicBaseUrl;
        this.mediaFiles = mediaFiles;
    }

    public MediaFile store(MultipartFile file, String usageType) throws IOException {
        String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        if (!ALLOWED.contains(ext)) {
            throw new IllegalArgumentException("Unsupported file type: " + ext);
        }
        Files.createDirectories(uploadDir);
        String stored = UUID.randomUUID() + "." + ext;
        Files.copy(file.getInputStream(), uploadDir.resolve(stored));
        MediaFile media = new MediaFile();
        media.originalName = original;
        media.storedName = stored;
        media.url = publicBaseUrl + "/uploads/" + stored;
        media.contentType = file.getContentType();
        media.size = file.getSize();
        media.usageType = usageType;
        return mediaFiles.save(media);
    }
}
