
package org.example.service;

import org.example.entity.StudentSkill;
import org.example.repository.StudentSkillRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentSkillService {

    private final StudentSkillRepository studentSkillRepository;

    public StudentSkillService(
            StudentSkillRepository studentSkillRepository) {
        this.studentSkillRepository = studentSkillRepository;
    }

    // Get all skills of a student profile
    public List<StudentSkill> getSkillsByProfileId(Long profileId) {
        return studentSkillRepository.findByStudentProfileId(profileId);
    }

    // Add or update a skill
    public StudentSkill saveSkill(StudentSkill skill) {
        return studentSkillRepository.save(skill);
    }

    // Delete a skill

    public void deleteSkill(Long skillId, Long profileId) {

        StudentSkill skill = studentSkillRepository.findById(skillId)
                .orElseThrow(() ->
                        new RuntimeException("Skill not found"));

        if (!skill.getStudentProfile().getId().equals(profileId)) {
            throw new RuntimeException("Unauthorized skill deletion");
        }

        studentSkillRepository.delete(skill);
    }


    // Get a skill after verifying ownership
    public StudentSkill getSkillById(Long skillId, Long profileId) {

        StudentSkill skill = studentSkillRepository.findById(skillId)
                .orElseThrow(() ->
                        new RuntimeException("Skill not found"));

        if (!skill.getStudentProfile().getId().equals(profileId)) {
            throw new RuntimeException("Unauthorized access to skill");
        }

        return skill;
    }

}
