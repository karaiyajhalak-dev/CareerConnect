
package org.example.controller;

import org.example.entity.StudentProfile;
import org.example.entity.User;
import org.example.repository.UserRepository;
import org.example.service.StudentProfileService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.validation.Valid;

@Controller
public class StudentProfileController {

    private final StudentProfileService studentProfileService;
    private final UserRepository userRepository;

    public StudentProfileController(
            StudentProfileService studentProfileService,
            UserRepository userRepository) {

        this.studentProfileService = studentProfileService;
        this.userRepository = userRepository;
    }

    // Display Student Profile
    @GetMapping("/student/profile")
    public String showProfile(
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        StudentProfile profile =
                studentProfileService.getProfileByUserId(user.getId());

        if (profile == null) {
            profile = new StudentProfile();
        }
        profile.setUser(user);

        model.addAttribute("profile", profile);
        model.addAttribute("name", user.getName());
        int completion =
                studentProfileService.calculateProfileCompletion(profile);

        model.addAttribute("completion", completion);

        return "student-profile";
    }

    // Save or Update Student Profile
    @PostMapping("/student/profile")
    public String saveProfile(
            @Valid @ModelAttribute("profile") StudentProfile profile,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Check validation errors

// Connect profile with logged-in student
        profile.setUser(user);

// Check validation errors
        if (bindingResult.hasErrors()) {
            model.addAttribute("name", user.getName());

            int completion =
                    studentProfileService.calculateProfileCompletion(profile);

            model.addAttribute("completion", completion);

            return "student-profile";
        }

        StudentProfile existingProfile =
                studentProfileService.getProfileByUserId(user.getId());

        if (existingProfile != null) {
            profile.setId(existingProfile.getId());
        } else {
            profile.setId(null);
        }

        // Connect profile with logged-in student
        profile.setUser(user);

        // Save or update profile
        studentProfileService.saveProfile(profile);

        return "redirect:/student/profile?success";
    }
}
