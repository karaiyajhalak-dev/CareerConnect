
package org.example.controller;

import org.example.entity.StudentProfile;
import org.example.entity.StudentProject;
import org.example.entity.User;
import org.example.repository.StudentProfileRepository;
import org.example.repository.UserRepository;
import org.example.service.StudentProjectService;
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
public class StudentProjectController {

    private final StudentProjectService studentProjectService;
    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;

    public StudentProjectController(
            StudentProjectService studentProjectService,
            StudentProfileRepository studentProfileRepository,
            UserRepository userRepository) {

        this.studentProjectService = studentProjectService;
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/student/projects")
    public String showProjects(Authentication authentication, Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            return "redirect:/student/profile";
        }

        model.addAttribute("projects",
                studentProjectService.getProjectsByProfileId(profile.getId()));

        model.addAttribute("project", new StudentProject());

        return "student-projects";
    }

    @PostMapping("/student/projects")
    public String saveProject(
            @Valid @ModelAttribute("project") StudentProject project,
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
            model.addAttribute("projects",
                    studentProjectService.getProjectsByProfileId(profile.getId()));

            return "student-projects";
        }

        project.setId(null);
        project.setStudentProfile(profile);

        studentProjectService.saveProject(project);

        return "redirect:/student/projects?success";
    }

    @GetMapping("/student/projects/edit/{projectId}")
    public String showEditProject(
            @PathVariable Long projectId,
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            return "redirect:/student/profile";
        }

        StudentProject project = studentProjectService.getProjectById(
                projectId, profile.getId());

        model.addAttribute("project", project);

        return "edit-student-project";
    }

    @PostMapping("/student/projects/edit/{projectId}")
    public String updateProject(
            @PathVariable Long projectId,
            @Valid @ModelAttribute("project") StudentProject project,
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

        StudentProject existingProject = studentProjectService.getProjectById(
                projectId, profile.getId());

        if (result.hasErrors()) {
            project.setId(projectId);
            model.addAttribute("project", project);
            return "edit-student-project";
        }

        existingProject.setProjectTitle(project.getProjectTitle());
        existingProject.setProjectDescription(project.getProjectDescription());
        existingProject.setTechnologiesUsed(project.getTechnologiesUsed());
        existingProject.setGithubUrl(project.getGithubUrl());
        existingProject.setLiveDemoUrl(project.getLiveDemoUrl());
        existingProject.setProjectDuration(project.getProjectDuration());

        studentProjectService.saveProject(existingProject);

        return "redirect:/student/projects?updated";
    }

    @PostMapping("/student/projects/delete/{projectId}")
    public String deleteProject(
            @PathVariable Long projectId,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElse(null);

        if (profile == null) {
            return "redirect:/student/profile";
        }

        studentProjectService.deleteProject(projectId, profile.getId());

        return "redirect:/student/projects?deleted";
    }
}
