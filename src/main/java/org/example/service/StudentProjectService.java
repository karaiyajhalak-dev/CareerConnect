package org.example.service;

import org.example.entity.StudentProject;
import org.example.repository.StudentProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentProjectService {

    private final StudentProjectRepository studentProjectRepository;

    public StudentProjectService(StudentProjectRepository studentProjectRepository) {
        this.studentProjectRepository = studentProjectRepository;
    }

    public List<StudentProject> getProjectsByProfileId(Long profileId) {
        return studentProjectRepository.findByStudentProfileId(profileId);
    }

    public StudentProject saveProject(StudentProject project) {
        return studentProjectRepository.save(project);
    }
    public StudentProject getProjectById(Long projectId, Long profileId) {

        StudentProject project = studentProjectRepository.findById(projectId)
                .orElseThrow(() ->
                        new RuntimeException("Project not found"));

        if (!project.getStudentProfile().getId().equals(profileId)) {
            throw new RuntimeException("Unauthorized access to project");
        }

        return project;
    }

    public void deleteProject(Long projectId, Long profileId) {

        StudentProject project = studentProjectRepository.findById(projectId)
                .orElseThrow(() ->
                        new RuntimeException("Project not found"));

        if (!project.getStudentProfile().getId().equals(profileId)) {
            throw new RuntimeException("Unauthorized project deletion");
        }

        studentProjectRepository.delete(project);
    }
}