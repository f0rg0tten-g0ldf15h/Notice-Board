package com.texas.Notices.FileStorage;

import com.texas.Notices.Exceptions.BadRequestException;
import com.texas.Notices.Exceptions.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageService {

    @Value("${app.upload-dir:Uploads}")
    private String uploadDir;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".pdf", ".jpg", ".jpeg", ".png", ".webp"
    );

    public String storeFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }

        String contentType = file.getContentType();

        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BadRequestException("Only PDF and image files are allowed");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null || !originalName.contains(".")) {
            throw new BadRequestException("Invalid file name");
        }

        String extension = originalName.substring(
                originalName.lastIndexOf(".")
        ).toLowerCase();

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Unsupported file extension");
        }

        String filename = UUID.randomUUID() + extension;

        try {
            Path directory = getUploadDirectory();
            Files.createDirectories(directory);

            Path destination = directory.resolve(filename).normalize();
            if (!destination.startsWith(directory)) {
                throw new BadRequestException("Invalid storage path");
            }

            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return filename;

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    public Resource loadFile(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            throw new ResourceNotFoundException("File not found");
        }

        try {
            Path directory = getUploadDirectory();
            Path resolved = directory.resolve(storedPath).normalize();

            if (!resolved.startsWith(directory)) {
                throw new BadRequestException("Invalid file path");
            }

            Resource resource = new UrlResource(resolved.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("File not found");
            }

            return resource;
        } catch (MalformedURLException e) {
            throw new RuntimeException("Could not read file", e);
        }
    }

    public void deleteFile(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            return;
        }

        try {
            Path directory = getUploadDirectory();
            Path resolved = directory.resolve(storedPath).normalize();

            if (!resolved.startsWith(directory)) {
                log.warn("Refused to delete file outside upload directory: {}", storedPath);
                return;
            }

            Files.deleteIfExists(resolved);
        } catch (IOException e) {
            log.warn("Failed to delete expired file {}: {}", storedPath, e.getMessage());
        }
    }

    private Path getUploadDirectory() {
        return Paths.get(uploadDir).toAbsolutePath().normalize();
    }
}
