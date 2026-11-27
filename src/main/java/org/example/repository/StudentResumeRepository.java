
package org.example.repository;

import org.example.entity.StudentResume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface StudentResumeRepository
        extends JpaRepository<StudentResume, Long> {

    Optional<StudentResume> findByStudentProfileId(Long profileId);

    @Modifying
    @Transactional
    @Query("DELETE FROM StudentResume sr WHERE sr.studentProfile.id = :profileId")
    int deleteByProfileId(@Param("profileId") Long profileId);
}
