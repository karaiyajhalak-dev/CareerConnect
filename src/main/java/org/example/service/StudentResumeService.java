
package org.example.service;

import org.example.entity.StudentProfile;
import org.example.entity.StudentResume;
import org.example.repository.StudentResumeRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

@Service
public class StudentResumeService {

    private final StudentResumeRepository studentResumeRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public StudentResumeService(
            StudentResumeRepository studentResumeRepository) {
        this.studentResumeRepository = studentResumeRepository;
    }

    public Optional<StudentResume> getResumeByProfileId(Long profileId) {
        return studentResumeRepository.findByStudentProfileId(profileId);
    }

    public StudentResume saveResume(StudentResume resume) {
        return studentResumeRepository.save(resume);
    }

    public void deleteResume(StudentResume resume) {
        studentResumeRepository.delete(resume);
    }

    public Path getResumeFilePath(Long profileId) throws IOException {

        StudentResume resume = studentResumeRepository
                .findByStudentProfileId(profileId)
                .orElseThrow(() ->
                        new IllegalArgumentException("No resume uploaded."));

        Path storagePath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Path filePath = Paths.get(resume.getFilePath())
                .toAbsolutePath()
                .normalize();

        if (!filePath.startsWith(storagePath)) {
            throw new IllegalArgumentException("Invalid resume file path.");
        }

        if (!Files.isRegularFile(filePath)) {
            throw new IllegalArgumentException("Resume file not found.");
        }

        return filePath;
    }

    public StudentResume uploadResume(
            MultipartFile file,
            StudentProfile profile) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a PDF file.");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "File size cannot exceed 5 MB.");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null ||
                !originalName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException(
                    "Only PDF files are allowed.");
        }

        if (!"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new IllegalArgumentException(
                    "Invalid file type. Please upload a PDF.");
        }

        byte[] signature = file.getBytes();

        if (signature.length < 5 ||
                signature[0] != '%' ||
                signature[1] != 'P' ||
                signature[2] != 'D' ||
                signature[3] != 'F' ||
                signature[4] != '-') {
            throw new IllegalArgumentException(
                    "The uploaded file is not a valid PDF.");
        }

        Path storagePath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(storagePath);

        String newFileName = UUID.randomUUID() + ".pdf";

        Path targetPath = storagePath.resolve(newFileName).normalize();

        if (!targetPath.startsWith(storagePath)) {
            throw new IllegalArgumentException("Invalid file path.");
        }

        Files.copy(
                file.getInputStream(),
                targetPath,
                StandardCopyOption.REPLACE_EXISTING);

        try {
            StudentResume resume = studentResumeRepository
                    .findByStudentProfileId(profile.getId())
                    .orElse(new StudentResume());

            String oldFilePath = resume.getFilePath();

            resume.setFileName(originalName);
            resume.setFilePath(targetPath.toString());
            resume.setStudentProfile(profile);

            StudentResume savedResume =
                    studentResumeRepository.save(resume);

            if (oldFilePath != null &&
                    !oldFilePath.equals(targetPath.toString())) {
                Files.deleteIfExists(Paths.get(oldFilePath));
            }

            return savedResume;

        } catch (RuntimeException | IOException exception) {
            Files.deleteIfExists(targetPath);
            throw exception;
        }
    }

    @Transactional
    public void deleteResumeByProfileId(Long profileId) throws IOException {

        StudentResume resume = studentResumeRepository
                .findByStudentProfileId(profileId)
                .orElseThrow(() ->
                        new IllegalArgumentException("No resume found."));

        Path storagePath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Path filePath = Paths.get(resume.getFilePath())
                .toAbsolutePath()
                .normalize();

        if (!filePath.startsWith(storagePath)) {
            throw new IllegalArgumentException("Invalid resume file path.");
        }

        int deletedRows =
                studentResumeRepository.deleteByProfileId(profileId);

        if (deletedRows != 1) {
            throw new IllegalStateException(
                    "Resume could not be deleted.");
        }

        Files.deleteIfExists(filePath);
    }
}
