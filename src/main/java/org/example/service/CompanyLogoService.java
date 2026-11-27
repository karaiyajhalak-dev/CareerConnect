
package org.example.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class CompanyLogoService {

    @Value("${company.logo.upload-dir}")
    private String uploadDir;


    public Resource loadLogo(String logoPath) throws IOException {

        if (logoPath == null || logoPath.isBlank()) {
            throw new IllegalArgumentException("Company logo not found.");
        }

        Path storagePath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Path filePath = Paths.get(logoPath)
                .toAbsolutePath()
                .normalize();

        // Prevent access to files outside the logo directory
        if (!filePath.startsWith(storagePath)) {
            throw new IllegalArgumentException("Invalid logo path.");
        }

        if (!Files.isRegularFile(filePath)) {
            throw new IOException("Company logo file does not exist.");
        }

        return new UrlResource(filePath.toUri());
    }


    public String uploadLogo(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a company logo.");
        }

        // Validate file size (maximum 5 MB)
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Logo size must not exceed 5 MB.");
        }

        // Validate file extension
        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null ||
                !originalFileName.matches("(?i)^.+\\.(png|jpg|jpeg)$")) {
            throw new IllegalArgumentException(
                    "Only PNG, JPG and JPEG files are allowed.");
        }

        // Validate content type
        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equals("image/png") ||
                        contentType.equals("image/jpeg"))) {
            throw new IllegalArgumentException(
                    "Invalid image file type.");
        }

        // Create upload directory
        Path storagePath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(storagePath);

        // Generate a unique file name
        String extension = originalFileName.substring(
                originalFileName.lastIndexOf("."));

        String newFileName = UUID.randomUUID() + extension;

        Path filePath = storagePath.resolve(newFileName)
                .normalize();

        if (!filePath.startsWith(storagePath)) {
            throw new IllegalArgumentException(
                    "Invalid file path.");
        }

        // Store uploaded logo
        file.transferTo(filePath);

        return filePath.toString();
    }
}
