
package org.example.controller;

import org.example.entity.Company;
import org.example.entity.User;
import org.example.repository.UserRepository;
import org.example.service.CompanyService;
import org.example.service.CompanyLogoService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/recruiter/company")
public class CompanyController {

    private final CompanyService companyService;
    private final CompanyLogoService companyLogoService;
    private final UserRepository userRepository;

    @GetMapping("/join")
    public String showJoinCompanyPage() {
        return "join-company";
    }

    @GetMapping("/recruiters")
    public String viewCompanyRecruiters(Authentication authentication,
                                        Model model) {

        List<User> recruiters = companyService.getRecruitersForCompany(
                authentication.getName()
        );

        model.addAttribute("recruiters", recruiters);

        return "company-recruiters";
    }
    @PostMapping("/join")
    public String joinCompany(
            @RequestParam("invitationCode") String invitationCode,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            companyService.joinCompanyForRecruiter(
                    authentication.getName(),
                    invitationCode
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "You have successfully joined the company."
            );

            return "redirect:/recruiter/company";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/recruiter/company/join";
        }
    }
    public CompanyController(
            CompanyService companyService,
            CompanyLogoService companyLogoService,
            UserRepository userRepository) {

        this.companyService = companyService;
        this.companyLogoService = companyLogoService;
        this.userRepository = userRepository;
    }

    // View company profile or show registration form
    @GetMapping
    public String showCompanyProfile(
            Authentication authentication,
            Model model) {

        return companyService
                .getCompanyForRecruiter(authentication.getName())
                .map(company -> {
                    model.addAttribute("company", company);
                    return "company-profile";
                })
                .orElseGet(() -> {
                    model.addAttribute("company", new Company());
                    return "create-company";
                });
    }

    @PostMapping("/leave")
    public String leaveCompany(
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            companyService.leaveCompany(authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "success",
                    "You have successfully left the company.");

            return "redirect:/recruiter/company";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());

            return "redirect:/recruiter/company";
        }
    }

    // Show company registration form
    @GetMapping("/create")
    public String showCompanyForm(Model model) {
        model.addAttribute("company", new Company());
        return "create-company";
    }

    // Save new company
    @PostMapping("/create")
    public String createCompany(
            @Valid @ModelAttribute("company") Company company,
            BindingResult result,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            return "create-company";
        }

        User recruiter = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Recruiter account not found."));

        try {
            companyService.createCompanyForRecruiter(company, recruiter);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Company profile created successfully!");

            return "redirect:/recruiter/company";

        } catch (IllegalStateException |
                 IllegalArgumentException exception) {

            model.addAttribute("errorMessage", exception.getMessage());
            return "create-company";
        }
    }

    // Show edit company form
    @GetMapping("/edit")
    public String showEditCompanyForm(
            Authentication authentication,
            Model model) {

        Company company = companyService
                .getCompanyForRecruiter(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Company profile not found."));

        model.addAttribute("company", company);

        return "edit-company";
    }

    // Update existing company
    @PostMapping("/edit")
    public String updateCompany(
            @Valid @ModelAttribute("company") Company company,
            BindingResult result,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            return "edit-company";
        }

        try {
            companyService.updateCompanyForRecruiter(
                    authentication.getName(), company);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Company profile updated successfully!");

            return "redirect:/recruiter/company";

        } catch (IllegalStateException |
                 IllegalArgumentException exception) {

            model.addAttribute("errorMessage", exception.getMessage());
            return "edit-company";
        }
    }

    // Upload company logo
    @PostMapping("/logo")
    public String uploadCompanyLogo(
            @RequestParam("logo") MultipartFile logo,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            companyService.updateCompanyLogo(
                    authentication.getName(), logo);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Company logo uploaded successfully!");

        } catch (IllegalArgumentException |
                 IllegalStateException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());

        } catch (IOException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to upload company logo. Please try again.");
        }

        return "redirect:/recruiter/company";
    }

    // Display company logo
    @GetMapping("/logo")
    public ResponseEntity<Resource> showCompanyLogo(
            Authentication authentication) throws IOException {

        Company company = companyService
                .getCompanyForRecruiter(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Company profile not found."));

        String logoPath = company.getCompanyLogoPath();

        Resource logo = companyLogoService.loadLogo(logoPath);

        MediaType mediaType;

        String lowerPath = logoPath.toLowerCase();

        if (lowerPath.endsWith(".png")) {
            mediaType = MediaType.IMAGE_PNG;
        } else if (lowerPath.endsWith(".jpg") ||
                lowerPath.endsWith(".jpeg")) {
            mediaType = MediaType.IMAGE_JPEG;
        } else {
            throw new IllegalArgumentException(
                    "Unsupported company logo format.");
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(logo);
    }
}
