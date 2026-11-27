package org.example.repository;

import org.example.entity.Job;
import org.example.entity.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDate;

public interface JobRepository extends JpaRepository<Job, Long> {

    // Find all jobs posted by a particular recruiter
    List<Job> findByPostedById(Long recruiterId);

    // Find all jobs belonging to a particular company
    List<Job> findByCompanyId(Long companyId);

    // Find jobs belonging to a company with a particular status
    List<Job> findByCompanyIdAndStatus(Long companyId, JobStatus status);

    // Find all jobs with a particular status
    List<Job> findByStatus(JobStatus status);

    List<Job> findByStatusAndApplicationDeadlineBefore(
            JobStatus status, LocalDate date);
}