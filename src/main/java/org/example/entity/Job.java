package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Basic job information
    @NotBlank(message = "Job title is required.")
    @Column(nullable = false, length = 150)
    private String jobTitle;

    @NotBlank(message = "Job description is required.")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String jobDescription;

    @NotBlank(message = "Required skills are required.")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String requiredSkills;

    @NotBlank(message = "Job category is required.")
    @Column(nullable = false, length = 100)
    private String jobCategory;

    @NotNull(message = "Job type is required.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobType jobType;

    // Work information
    @NotNull(message = "Work mode is required.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkMode workMode;

    @NotBlank(message = "Job location is required.")
    @Column(nullable = false, length = 150)
    private String location;

    @NotBlank(message = "Experience requirement is required.")
    @Column(nullable = false, length = 100)
    private String experienceRequired;

    @NotBlank(message = "Minimum qualification is required.")
    @Column(nullable = false, length = 150)
    private String minimumQualification;

    @Column(columnDefinition = "TEXT")
    private String eligibleBranches;

    @DecimalMin(value = "0.0", message = "Minimum CGPA cannot be negative.")
    @DecimalMax(value = "10.0", message = "Minimum CGPA cannot exceed 10.")
    private Double minimumCgpa;

    @NotNull(message = "Please specify whether backlogs are allowed.")
    @Column(nullable = false)
    private Boolean backlogsAllowed;

    // Salary and openings
    @DecimalMin(value = "0.0", message = "Minimum salary cannot be negative.")
    private BigDecimal minimumSalary;

    @DecimalMin(value = "0.0", message = "Maximum salary cannot be negative.")
    private BigDecimal maximumSalary;

    @NotNull(message = "Number of openings is required.")
    @Min(value = 1, message = "At least one opening is required.")
    @Column(nullable = false)
    private Integer numberOfOpenings;

    // Application deadline
    @NotNull(message = "Application deadline is required.")
    @FutureOrPresent(message = "Application deadline cannot be in the past.")
    @Column(nullable = false)
    private LocalDate applicationDeadline;

    // Job status
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status = JobStatus.DRAFT;

    // Company that owns this job
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    // Recruiter who created this job
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posted_by", nullable = false)
    private User postedBy;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Job() {
    }

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public String getJobCategory() {
        return jobCategory;
    }

    public void setJobCategory(String jobCategory) {
        this.jobCategory = jobCategory;
    }

    public JobType getJobType() {
        return jobType;
    }

    public void setJobType(JobType jobType) {
        this.jobType = jobType;
    }

    public WorkMode getWorkMode() {
        return workMode;
    }

    public void setWorkMode(WorkMode workMode) {
        this.workMode = workMode;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getExperienceRequired() {
        return experienceRequired;
    }

    public void setExperienceRequired(String experienceRequired) {
        this.experienceRequired = experienceRequired;
    }

    public String getMinimumQualification() {
        return minimumQualification;
    }

    public void setMinimumQualification(String minimumQualification) {
        this.minimumQualification = minimumQualification;
    }

    public String getEligibleBranches() {
        return eligibleBranches;
    }

    public void setEligibleBranches(String eligibleBranches) {
        this.eligibleBranches = eligibleBranches;
    }

    public Double getMinimumCgpa() {
        return minimumCgpa;
    }

    public void setMinimumCgpa(Double minimumCgpa) {
        this.minimumCgpa = minimumCgpa;
    }

    public Boolean getBacklogsAllowed() {
        return backlogsAllowed;
    }

    public void setBacklogsAllowed(Boolean backlogsAllowed) {
        this.backlogsAllowed = backlogsAllowed;
    }

    public BigDecimal getMinimumSalary() {
        return minimumSalary;
    }

    public void setMinimumSalary(BigDecimal minimumSalary) {
        this.minimumSalary = minimumSalary;
    }

    public BigDecimal getMaximumSalary() {
        return maximumSalary;
    }

    public void setMaximumSalary(BigDecimal maximumSalary) {
        this.maximumSalary = maximumSalary;
    }

    public Integer getNumberOfOpenings() {
        return numberOfOpenings;
    }

    public void setNumberOfOpenings(Integer numberOfOpenings) {
        this.numberOfOpenings = numberOfOpenings;
    }

    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }

    public void setApplicationDeadline(LocalDate applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }

    public JobStatus getStatus() {
        return status;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public User getPostedBy() {
        return postedBy;
    }

    public void setPostedBy(User postedBy) {
        this.postedBy = postedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}