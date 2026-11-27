
package org.example.repository;

import org.example.entity.StudentSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentSkillRepository
        extends JpaRepository<StudentSkill, Long> {

    List<StudentSkill> findByStudentProfileId(Long profileId);

    long countByStudentProfileId(Long profileId);

}
