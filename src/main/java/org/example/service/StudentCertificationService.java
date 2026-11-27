
package org.example.service;

import org.example.entity.StudentCertification;
import org.example.repository.StudentCertificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentCertificationService {

    private final StudentCertificationRepository studentCertificationRepository;

    public StudentCertificationService(
            StudentCertificationRepository studentCertificationRepository) {

        this.studentCertificationRepository = studentCertificationRepository;
    }

    public List<StudentCertification> getCertificationsByProfileId(Long profileId) {
        return studentCertificationRepository.findByStudentProfileId(profileId);
    }

    public StudentCertification saveCertification(StudentCertification certification) {
        return studentCertificationRepository.save(certification);
    }

    public StudentCertification getCertificationById(
            Long certificationId, Long profileId) {

        StudentCertification certification =
                studentCertificationRepository.findById(certificationId)
                        .orElseThrow(() ->
                                new RuntimeException("Certification not found"));

        if (!certification.getStudentProfile().getId().equals(profileId)) {
            throw new RuntimeException("Unauthorized access to certification");
        }

        return certification;
    }

    public void deleteCertification(Long certificationId, Long profileId) {

        StudentCertification certification =
                studentCertificationRepository.findById(certificationId)
                        .orElseThrow(() ->
                                new RuntimeException("Certification not found"));

        if (!certification.getStudentProfile().getId().equals(profileId)) {
            throw new RuntimeException("Unauthorized certification deletion");
        }

        studentCertificationRepository.delete(certification);
    }
}
