
package org.example.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import org.example.validation.ValidPassingYear;
import jakarta.validation.constraints.Pattern;
import java.util.List;


@Entity
@Table(name = "student_profiles")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link with User account
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @OneToMany(mappedBy = "studentProfile",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<StudentProject> projects;

    // 1. Personal Information
    @Pattern(
            regexp = "^[6-9][0-9]{9}$",
            message = "Enter a valid 10-digit Indian mobile number"
    )
    private String phone;

    @OneToMany(mappedBy = "studentProfile",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<StudentCertification> certifications;


    private LocalDate dateOfBirth;

    private String gender;

    private String location;

    private String profilePhotoPath;

    // 2. 10th Standard
    private String tenthSchoolName;

    private String tenthBoard;

    @PositiveOrZero(message = "Passing year cannot be negative")
    @ValidPassingYear(message = "10th passing year cannot be in the future")
    private Integer tenthPassingYear;


    @DecimalMin(value = "0.0", message = "Percentage cannot be less than 0")
    @DecimalMax(value = "100.0", message = "Percentage cannot exceed 100")
    private Double tenthPercentage;

    // 12th Standard / Diploma
    private String twelfthInstitutionName;

    private String twelfthBoard;

    @PositiveOrZero(message = "Passing year cannot be negative")
    @ValidPassingYear(message = "12th passing year cannot be in the future")
    private Integer twelfthPassingYear;

    @DecimalMin(value = "0.0", message = "Percentage cannot be less than 0")
    @DecimalMax(value = "100.0", message = "Percentage cannot exceed 100")
    private Double twelfthPercentage;

    // Graduation Information
    private String collegeName;

    private String universityName;

    private String degree;

    private String branch;

    @PositiveOrZero(message = "Graduation year cannot be negative")
    private Integer graduationYear;

    @DecimalMin(value = "0.0", message = "CGPA cannot be less than 0")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10")
    private Double cgpa;

    // Backlogs
    @PositiveOrZero(message = "Current backlogs cannot be negative")
    private Integer currentBacklogs;


    @PositiveOrZero(message = "Previous backlogs cannot be negative")
    private Integer previousBacklogs;

    // 3. Professional Links
    private String linkedInUrl;

    private String githubUrl;

    private String portfolioUrl;

    // 4. Career Preferences
    private String preferredJobRole;

    private String preferredJobLocation;

    private BigDecimal expectedSalary;

    @OneToMany(mappedBy = "studentProfile",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<StudentSkill> skills;

    @OneToOne(mappedBy = "studentProfile",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private StudentResume resume;

    public StudentProfile() {
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getProfilePhotoPath() {
        return profilePhotoPath;
    }

    public void setProfilePhotoPath(String profilePhotoPath) {
        this.profilePhotoPath = profilePhotoPath;
    }

    public String getTenthSchoolName() {
        return tenthSchoolName;
    }

    public void setTenthSchoolName(String tenthSchoolName) {
        this.tenthSchoolName = tenthSchoolName;
    }

    public String getTenthBoard() {
        return tenthBoard;
    }

    public void setTenthBoard(String tenthBoard) {
        this.tenthBoard = tenthBoard;
    }

    public Integer getTenthPassingYear() {
        return tenthPassingYear;
    }

    public void setTenthPassingYear(Integer tenthPassingYear) {
        this.tenthPassingYear = tenthPassingYear;
    }

    public Double getTenthPercentage() {
        return tenthPercentage;
    }

    public void setTenthPercentage(Double tenthPercentage) {
        this.tenthPercentage = tenthPercentage;
    }

    public String getTwelfthInstitutionName() {
        return twelfthInstitutionName;
    }

    public void setTwelfthInstitutionName(String twelfthInstitutionName) {
        this.twelfthInstitutionName = twelfthInstitutionName;
    }

    public String getTwelfthBoard() {
        return twelfthBoard;
    }

    public void setTwelfthBoard(String twelfthBoard) {
        this.twelfthBoard = twelfthBoard;
    }

    public Integer getTwelfthPassingYear() {
        return twelfthPassingYear;
    }

    public void setTwelfthPassingYear(Integer twelfthPassingYear) {
        this.twelfthPassingYear = twelfthPassingYear;
    }

    public Double getTwelfthPercentage() {
        return twelfthPercentage;
    }

    public void setTwelfthPercentage(Double twelfthPercentage) {
        this.twelfthPercentage = twelfthPercentage;
    }

    public String getCollegeName() {
        return collegeName;
    }

    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public String getUniversityName() {
        return universityName;
    }

    public void setUniversityName(String universityName) {
        this.universityName = universityName;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }

    public Integer getCurrentBacklogs() {
        return currentBacklogs;
    }

    public void setCurrentBacklogs(Integer currentBacklogs) {
        this.currentBacklogs = currentBacklogs;
    }

    public Integer getPreviousBacklogs() {
        return previousBacklogs;
    }

    public void setPreviousBacklogs(Integer previousBacklogs) {
        this.previousBacklogs = previousBacklogs;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getPortfolioUrl() {
        return portfolioUrl;
    }

    public void setPortfolioUrl(String portfolioUrl) {
        this.portfolioUrl = portfolioUrl;
    }

    public String getPreferredJobRole() {
        return preferredJobRole;
    }

    public void setPreferredJobRole(String preferredJobRole) {
        this.preferredJobRole = preferredJobRole;
    }

    public String getPreferredJobLocation() {
        return preferredJobLocation;
    }

    public void setPreferredJobLocation(String preferredJobLocation) {
        this.preferredJobLocation = preferredJobLocation;
    }

    public BigDecimal getExpectedSalary() {
        return expectedSalary;
    }

    public void setExpectedSalary(BigDecimal expectedSalary) {
        this.expectedSalary = expectedSalary;
    }
}
