
package org.example.controller;

import jakarta.validation.Valid;
import org.example.entity.Job;
import org.example.service.JobService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/recruiter/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // View all jobs belonging to the recruiter's company
    @GetMapping
    public String viewJobs(Authentication authentication, Model model) {

        model.addAttribute("jobs",
                jobService.getCompanyJobs(authentication.getName()));

        return "recruiter-jobs";
    }

    // Show create job form
    @GetMapping("/create")
    public String showCreateJobForm(Model model) {

        model.addAttribute("job", new Job());

        return "create-job";
    }

    // Create a new job
    @PostMapping("/create")
    public String createJob(
            @Valid @ModelAttribute("job") Job job,
            BindingResult result,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            return "create-job";
        }

        try {
            jobService.createJob(job, authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "success", "Job created successfully as a draft.");

            return "redirect:/recruiter/jobs";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "create-job";
        }
    }

    // Show edit job form
    @GetMapping("/edit/{id}")
    public String showEditJobForm(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute("job",
                    jobService.getCompanyJobById(
                            id, authentication.getName()));

            return "edit-job";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/recruiter/jobs";
        }
    }

    // Update existing job
    @PostMapping("/edit/{id}")
    public String updateJob(
            @PathVariable Long id,
            @Valid @ModelAttribute("job") Job job,
            BindingResult result,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "edit-job";
        }

        try {
            jobService.updateJob(id, job, authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "success", "Job updated successfully.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/recruiter/jobs";
    }

    // Publish draft job
    @PostMapping("/publish/{id}")
    public String publishJob(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            jobService.publishJob(id, authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "success", "Job published successfully.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/recruiter/jobs";
    }

    // Close open job
    @PostMapping("/close/{id}")
    public String closeJob(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            jobService.closeJob(id, authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "success", "Job closed successfully.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/recruiter/jobs";
    }

    // Delete job
    @PostMapping("/delete/{id}")
    public String deleteJob(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            jobService.deleteJob(id, authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "success", "Job deleted successfully.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/recruiter/jobs";
    }
}
