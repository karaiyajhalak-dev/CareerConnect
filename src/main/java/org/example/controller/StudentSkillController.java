
package org.example.controller;

import org.example.entity.StudentProfile;
import org.example.entity.StudentSkill;
import org.example.entity.User;
import org.example.repository.StudentProfileRepository;
import org.example.repository.UserRepository;
import org.example.service.StudentSkillService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class StudentSkillController {

    private final StudentSkillService studentSkillService;
    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;

    public StudentSkillController(
            StudentSkillService studentSkillService,
            StudentProfileRepository studentProfileRepository,
            UserRepository userRepository) {

        this.studentSkillService = studentSkillService;
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
    }

    // Display student skills
    @GetMapping("/student/skills")
    public String showSkills(
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        StudentProfile profile =
                studentProfileRepository.findByUserId(user.getId())
                        .orElse(null);

        if (profile == null) {
            return "redirect:/student/profile";
        }

        model.addAttribute("skills",
                studentSkillService.getSkillsByProfileId(profile.getId()));

        model.addAttribute("skill", new StudentSkill());

        return "student-skills";
    }

    // Add a new skill
    @PostMapping("/student/skills")
    public String addSkill(
            @Valid @ModelAttribute("skill") StudentSkill skill,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        StudentProfile profile =
                studentProfileRepository.findByUserId(user.getId())
                        .orElse(null);

        if (profile == null) {
            return "redirect:/student/profile";
        }

        if (bindingResult.hasErrors()) {

            model.addAttribute("skills",
                    studentSkillService.getSkillsByProfileId(profile.getId()));

            return "student-skills";
        }

        skill.setId(null);
        skill.setStudentProfile(profile);

        studentSkillService.saveSkill(skill);

        return "redirect:/student/skills?success";
    }


    // Delete a skill
    @PostMapping("/student/skills/delete/{skillId}")
    public String deleteSkill(
            @PathVariable Long skillId,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        StudentProfile profile =
                studentProfileRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new RuntimeException("Profile not found"));

        studentSkillService.deleteSkill(skillId, profile.getId());

        return "redirect:/student/skills?deleted";
    }


    // Display edit skill form
    @GetMapping("/student/skills/edit/{skillId}")
    public String showEditSkillForm(
            @PathVariable Long skillId,
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        StudentProfile profile =
                studentProfileRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new RuntimeException("Profile not found"));

        StudentSkill skill =
                studentSkillService.getSkillById(skillId, profile.getId());

        model.addAttribute("skill", skill);

        return "edit-student-skill";
    }


    // Update existing skill
    @PostMapping("/student/skills/edit/{skillId}")
    public String updateSkill(
            @PathVariable Long skillId,
            @Valid @ModelAttribute("skill") StudentSkill skill,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        StudentProfile profile =
                studentProfileRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new RuntimeException("Profile not found"));

        StudentSkill existingSkill =
                studentSkillService.getSkillById(skillId, profile.getId());

        if (bindingResult.hasErrors()) {
            skill.setId(skillId);
            model.addAttribute("skillId", skillId);
            return "edit-student-skill";
        }

        existingSkill.setSkillName(skill.getSkillName());
        existingSkill.setProficiencyLevel(skill.getProficiencyLevel());

        studentSkillService.saveSkill(existingSkill);

        return "redirect:/student/skills?updated";
    }


}
