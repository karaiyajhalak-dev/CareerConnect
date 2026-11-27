
package org.example.repository;

import org.example.entity.StudentProject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentProjectRepository
        extends JpaRepository<StudentProject, Long> {

    List<StudentProject> findByStudentProfileId(Long profileId);
}
