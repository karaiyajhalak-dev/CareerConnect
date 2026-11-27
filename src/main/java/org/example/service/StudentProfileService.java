
package org.example.service;

import org.example.entity.StudentProfile;
import org.example.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;
import org.example.repository.StudentSkillRepository;

@Service
public class StudentProfileService {

    private final StudentProfileRepository studentProfileRepository;
    private final StudentSkillRepository studentSkillRepository;

    public StudentProfileService(
            StudentProfileRepository studentProfileRepository,
            StudentSkillRepository studentSkillRepository) {

        this.studentProfileRepository = studentProfileRepository;
        this.studentSkillRepository = studentSkillRepository;
    }

    public StudentProfile getProfileByUserId(Long userId) {
        return studentProfileRepository.findByUserId(userId)
                .orElse(null);
    }

    public StudentProfile saveProfile(StudentProfile profile) {
        return studentProfileRepository.save(profile);
    }


    public int calculateProfileCompletion(StudentProfile profile) {

        if (profile == null) {
            return 0;
        }

        // 1. Personal Information (15%)
        int personalCompleted = 0;

        if (profile.getUser() != null &&
                isFilled(profile.getUser().getName())) {
            personalCompleted++;
        }

        if (isFilled(profile.getPhone()) &&
                profile.getPhone().matches("^[6-9][0-9]{9}$")) {
            personalCompleted++;
        }

        if (isFilled(profile.getDateOfBirth())) personalCompleted++;
        if (isFilled(profile.getGender())) personalCompleted++;
        if (isFilled(profile.getLocation())) personalCompleted++;

        double personalScore =
                (personalCompleted / 5.0) * 15;


        // 2. Academic Information (35%)
        int academicCompleted = 0;

        if (isFilled(profile.getTenthSchoolName())) academicCompleted++;
        if (isFilled(profile.getTenthBoard())) academicCompleted++;
        if (isFilled(profile.getTenthPassingYear())) academicCompleted++;
        if (isFilled(profile.getTenthPercentage())) academicCompleted++;

        if (isFilled(profile.getTwelfthInstitutionName())) academicCompleted++;
        if (isFilled(profile.getTwelfthBoard())) academicCompleted++;
        if (isFilled(profile.getTwelfthPassingYear())) academicCompleted++;
        if (isFilled(profile.getTwelfthPercentage())) academicCompleted++;

        if (isFilled(profile.getCollegeName())) academicCompleted++;
        if (isFilled(profile.getUniversityName())) academicCompleted++;
        if (isFilled(profile.getDegree())) academicCompleted++;
        if (isFilled(profile.getBranch())) academicCompleted++;
        if (isFilled(profile.getGraduationYear())) academicCompleted++;
        if (isFilled(profile.getCgpa())) academicCompleted++;

        if (isFilled(profile.getCurrentBacklogs())) academicCompleted++;
        if (isFilled(profile.getPreviousBacklogs())) academicCompleted++;

        double academicScore =
                (academicCompleted / 16.0) * 35;


        // 3. Professional Links (10%)
        int professionalCompleted = 0;

        if (isFilled(profile.getLinkedInUrl())) professionalCompleted++;
        if (isFilled(profile.getGithubUrl())) professionalCompleted++;
        if (isFilled(profile.getPortfolioUrl())) professionalCompleted++;

        double professionalScore =
                (professionalCompleted / 3.0) * 10;


        // 4. Career Preferences (20%)
        int careerCompleted = 0;

        if (isFilled(profile.getPreferredJobRole())) careerCompleted++;
        if (isFilled(profile.getPreferredJobLocation())) careerCompleted++;
        if (isFilled(profile.getExpectedSalary())) careerCompleted++;

        double careerScore =
                (careerCompleted / 3.0) * 20;


        // 5. Technical Skills (20%)
        long skillCount = 0;

        if (profile.getId() != null) {
            skillCount = studentSkillRepository
                    .countByStudentProfileId(profile.getId());
        }

        double skillScore =
                (Math.min(skillCount, 5) / 5.0) * 20;


        // Total Profile Completion
        return (int) Math.round(
                personalScore +
                        academicScore +
                        professionalScore +
                        careerScore +
                        skillScore
        );
    }


    // Checks whether a field contains a value
    private boolean isFilled(Object value) {

        if (value == null) {
            return false;
        }

        if (value instanceof String) {
            return !((String) value).trim().isEmpty();
        }

        return true;
    }

}
