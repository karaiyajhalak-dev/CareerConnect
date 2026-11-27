
package org.example.controller;

import org.example.entity.User;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

@Controller
public class RecruiterDashboardController {

    private final UserRepository userRepository;

    public RecruiterDashboardController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/recruiter/dashboard")
    public String showRecruiterDashboard(
            Authentication authentication, Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("name", user.getName());

        return "recruiter-dashboard";
    }
}
