
package org.example.controller;

import org.example.entity.StudentCertification;
import org.example.entity.StudentProfile;
import org.example.entity.User;
import org.example.repository.StudentCertificationRepository;
import org.example.repository.StudentProfileRepository;
import org.example.repository.UserRepository;
import org.example.service.StudentCertificationService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class StudentCertificationController {

    private final StudentCertificationService studentCertificationService;
    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;

    public StudentCertificationController(
            StudentCertificationService studentCertificationService,
            StudentProfileRepository studentProfileRepository,
            UserRepository userRepository) {

        this.studentCertificationService = studentCertificationService;
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/student/certifications")
    public String showCertifications(
            Authentication authentication, Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            return "redirect:/student/profile";
        }

        model.addAttribute("certifications",
                studentCertificationService.getCertificationsByProfileId(
                        profile.getId()));

        model.addAttribute("certification", new StudentCertification());

        return "student-certifications";
    }

    @PostMapping("/student/certifications")
    public String saveCertification(
            @Valid @ModelAttribute("certification")
            StudentCertification certification,
            BindingResult result,
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            return "redirect:/student/profile";
        }

        if (result.hasErrors()) {
            model.addAttribute("certifications",
                    studentCertificationService.getCertificationsByProfileId(
                            profile.getId()));

            return "student-certifications";
        }

        certification.setId(null);
        certification.setStudentProfile(profile);

        studentCertificationService.saveCertification(certification);

        return "redirect:/student/certifications?success";
    }

    @GetMapping("/student/certifications/edit/{certificationId}")
    public String showEditCertification(
            @PathVariable Long certificationId,
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            return "redirect:/student/profile";
        }

        StudentCertification certification =
                studentCertificationService.getCertificationById(
                        certificationId, profile.getId());

        model.addAttribute("certification", certification);

        return "edit-student-certification";
    }

    @PostMapping("/student/certifications/edit/{certificationId}")
    public String updateCertification(
            @PathVariable Long certificationId,
            @Valid @ModelAttribute("certification")
            StudentCertification certification,
            BindingResult result,
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            return "redirect:/student/profile";
        }

        StudentCertification existingCertification =
                studentCertificationService.getCertificationById(
                        certificationId, profile.getId());

        if (result.hasErrors()) {
            certification.setId(certificationId);
            model.addAttribute("certification", certification);
            return "edit-student-certification";
        }

        existingCertification.setCertificateName(certification.getCertificateName());
        existingCertification.setIssuingOrganization(
                certification.getIssuingOrganization());
        existingCertification.setIssueDate(certification.getIssueDate());
        existingCertification.setExpirationDate(certification.getExpirationDate());
        existingCertification.setCredentialId(certification.getCredentialId());
        existingCertification.setCredentialUrl(certification.getCredentialUrl());

        studentCertificationService.saveCertification(existingCertification);

        return "redirect:/student/certifications?updated";
    }

    @PostMapping("/student/certifications/delete/{certificationId}")
    public String deleteCertification(
            @PathVariable Long certificationId,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            return "redirect:/student/profile";
        }

        studentCertificationService.deleteCertification(
                certificationId, profile.getId());

        return "redirect:/student/certifications?deleted";
    }
}
