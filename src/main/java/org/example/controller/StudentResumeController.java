
package org.example.controller;

import org.example.entity.StudentProfile;
import org.example.entity.StudentResume;
import org.example.entity.User;
import org.example.repository.StudentProfileRepository;
import org.example.repository.UserRepository;
import org.example.service.StudentResumeService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Path;

@Controller
@RequestMapping("/student/resume")
public class StudentResumeController {

    private final StudentResumeService studentResumeService;
    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;

    public StudentResumeController(
            StudentResumeService studentResumeService,
            StudentProfileRepository studentProfileRepository,
            UserRepository userRepository) {
        this.studentResumeService = studentResumeService;
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String showResumePage(
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        StudentProfile profile = studentProfileRepository
                .findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            return "redirect:/student/profile";
        }

        StudentResume resume = studentResumeService
                .getResumeByProfileId(profile.getId())
                .orElse(null);

        model.addAttribute("resume", resume);

        return "student-resume";
    }

    @PostMapping("/upload")
    public String uploadResume(
            @RequestParam("resumeFile") MultipartFile file,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException("User not found"));

            StudentProfile profile = studentProfileRepository
                    .findByUserId(user.getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Please complete your profile first."));

            studentResumeService.uploadResume(file, profile);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Resume uploaded successfully.");

        } catch (IllegalArgumentException | IOException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return "redirect:/student/resume";
    }

    @GetMapping("/view")
    public ResponseEntity<Resource> viewResume(
            Authentication authentication) throws IOException {

        Path filePath = getLoggedInStudentResumePath(authentication);
        Resource resource = new UrlResource(filePath.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"resume.pdf\"")
                .body(resource);
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadResume(
            Authentication authentication) throws IOException {

        Path filePath = getLoggedInStudentResumePath(authentication);
        Resource resource = new UrlResource(filePath.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"resume.pdf\"")
                .body(resource);
    }

    @PostMapping("/delete")
    public String deleteResume(
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException("User not found"));

            StudentProfile profile = studentProfileRepository
                    .findByUserId(user.getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Student profile not found."));

            studentResumeService.deleteResumeByProfileId(profile.getId());

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Resume deleted successfully.");

        } catch (IllegalArgumentException | IOException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return "redirect:/student/resume";
    }

    private Path getLoggedInStudentResumePath(
            Authentication authentication) throws IOException {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        StudentProfile profile = studentProfileRepository
                .findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Student profile not found"));

        return studentResumeService.getResumeFilePath(profile.getId());
    }
}
