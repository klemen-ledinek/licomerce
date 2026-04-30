package com.klemen.licomerce.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Handles saving and deleting uploaded image files on disk.
 *
 * Key concepts:
 *   @Value           — injects a value from application.properties at startup.
 *   MultipartFile    — Spring's representation of an uploaded file from a form.
 *   java.nio.file    — modern Java file API (safer than old java.io.File).
 *   UUID             — random unique prefix to avoid filename collisions.
 */
@Service
public class ImageService {

    /** Injected from app.upload.dir in application.properties */
    @Value("${app.upload.dir}")
    private String uploadDir;

    /**
     * Saves the uploaded file to disk and returns the stored filename.
     * The file is accessible at /uploads/{filename} in the browser.
     */
    public String store(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(uploadDir);

        // Create the uploads directory if it does not exist yet
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Prefix with a UUID so two users uploading "photo.jpg" don't overwrite each other
        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Files.copy(file.getInputStream(), uploadPath.resolve(filename));
        return filename;
    }

    /** Removes the file from disk when a product is deleted or its image replaced. */
    public void delete(String filename) throws IOException {
        Files.deleteIfExists(Paths.get(uploadDir).resolve(filename));
    }
}
