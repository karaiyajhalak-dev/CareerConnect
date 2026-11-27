package org.example.service;

import org.example.entity.*;
import org.example.repository.CompanyRepository;
import org.example.repository.JobRepository;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;

    public JobService(JobRepository jobRepository,
                      UserRepository userRepository,
                      CompanyRepository companyRepository) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
    }

    // Get the authenticated recruiter and verify company membership
    private User getRecruiterWithCompany(String email) {

        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Recruiter not found."));

        if (recruiter.getRole() != Role.RECRUITER) {
            throw new IllegalArgumentException(
                    "Only recruiters can manage jobs.");
        }

        if (recruiter.getCompany() == null) {
            throw new IllegalArgumentException(
                    "Please join a company before managing jobs.");
        }

        return recruiter;
    }
    public void expireJobs() {

        List<Job> expiredJobs = jobRepository
                .findByStatusAndApplicationDeadlineBefore(
                        JobStatus.OPEN,
                        LocalDate.now()
                );

        for (Job job : expiredJobs) {
            job.setStatus(JobStatus.EXPIRED);
        }

        jobRepository.saveAll(expiredJobs);
    }

    // Create a new job
    @Transactional
    public Job createJob(Job job, String email) {

        User recruiter = getRecruiterWithCompany(email);

        job.setId(null);
        job.setCompany(recruiter.getCompany());
        job.setPostedBy(recruiter);
        job.setStatus(JobStatus.DRAFT);

        return jobRepository.save(job);
    }

    // Get all jobs belonging to the recruiter's company
    @Transactional(readOnly = true)
    public List<Job> getCompanyJobs(String email) {

        User recruiter = getRecruiterWithCompany(email);

        return jobRepository.findByCompanyId(
                recruiter.getCompany().getId());
    }

    // Get a particular job, only if it belongs to the recruiter's company
    @Transactional(readOnly = true)
    public Job getCompanyJobById(Long jobId, String email) {

        User recruiter = getRecruiterWithCompany(email);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found."));

        if (!job.getCompany().getId()
                .equals(recruiter.getCompany().getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to access this job.");
        }

        return job;
    }

    // Update an existing company job
    @Transactional
    public Job updateJob(Long jobId, Job updatedJob, String email) {

        Job existingJob = getCompanyJobById(jobId, email);

        existingJob.setJobTitle(updatedJob.getJobTitle());
        existingJob.setJobDescription(updatedJob.getJobDescription());
        existingJob.setRequiredSkills(updatedJob.getRequiredSkills());
        existingJob.setJobCategory(updatedJob.getJobCategory());
        existingJob.setJobType(updatedJob.getJobType());
        existingJob.setWorkMode(updatedJob.getWorkMode());
        existingJob.setLocation(updatedJob.getLocation());
        existingJob.setExperienceRequired(updatedJob.getExperienceRequired());
        existingJob.setMinimumQualification(
                updatedJob.getMinimumQualification());
        existingJob.setEligibleBranches(updatedJob.getEligibleBranches());
        existingJob.setMinimumCgpa(updatedJob.getMinimumCgpa());
        existingJob.setBacklogsAllowed(updatedJob.getBacklogsAllowed());
        existingJob.setMinimumSalary(updatedJob.getMinimumSalary());
        existingJob.setMaximumSalary(updatedJob.getMaximumSalary());
        existingJob.setNumberOfOpenings(updatedJob.getNumberOfOpenings());
        existingJob.setApplicationDeadline(
                updatedJob.getApplicationDeadline());

        return jobRepository.save(existingJob);
    }

    // Publish a draft job
    @Transactional
    public Job publishJob(Long jobId, String email) {

        Job job = getCompanyJobById(jobId, email);

        if (job.getStatus() != JobStatus.DRAFT) {
            throw new IllegalArgumentException(
                    "Only draft jobs can be published.");
        }

        job.setStatus(JobStatus.OPEN);

        return jobRepository.save(job);
    }

    // Close an open job
    @Transactional
    public Job closeJob(Long jobId, String email) {

        Job job = getCompanyJobById(jobId, email);

        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalArgumentException(
                    "Only open jobs can be closed.");
        }

        job.setStatus(JobStatus.CLOSED);

        return jobRepository.save(job);
    }

    // Delete a company job
    @Transactional
    public void deleteJob(Long jobId, String email) {

        Job job = getCompanyJobById(jobId, email);

        jobRepository.delete(job);
    }
}