
package org.example.service;

import org.example.entity.Company;
import org.example.entity.Role;
import org.example.entity.User;
import org.example.repository.CompanyRepository;
import org.example.repository.UserRepository;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CompanyLogoService companyLogoService;
    private static final String CODE_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final SecureRandom RANDOM = new SecureRandom();

    public CompanyService(
            CompanyRepository companyRepository,
            UserRepository userRepository,
            CompanyLogoService companyLogoService) {

        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.companyLogoService = companyLogoService;
    }

    @Transactional
    public void leaveCompany(String email) {

        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Recruiter not found."));

        if (recruiter.getRole() != Role.RECRUITER) {
            throw new IllegalArgumentException(
                    "Only recruiters can leave a company.");
        }

        if (recruiter.getCompany() == null) {
            throw new IllegalArgumentException(
                    "You are not associated with any company.");
        }

        recruiter.setCompany(null);

        userRepository.save(recruiter);
    }
    private String generateInvitationCode() {

        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 8; i++) {
            int index = RANDOM.nextInt(CODE_CHARACTERS.length());

            code.append(CODE_CHARACTERS.charAt(index));
        }

        return code.toString();
    }
    @Transactional(readOnly = true)
    public List<User> getRecruitersForCompany(String email) {

        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Recruiter not found."));

        if (recruiter.getRole() != Role.RECRUITER) {
            throw new IllegalArgumentException("User is not a recruiter.");
        }

        Company company = recruiter.getCompany();

        if (company == null) {
            throw new IllegalArgumentException(
                    "Recruiter is not associated with any company.");
        }

        return userRepository.findByCompany_IdAndRole(
                company.getId(),
                Role.RECRUITER
        );
    }
    @Transactional
    public void joinCompanyForRecruiter(String email, String invitationCode) {

        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Recruiter not found."));

        if (recruiter.getRole() != Role.RECRUITER) {
            throw new IllegalArgumentException("Only recruiters can join a company.");
        }

        if (recruiter.getCompany() != null) {
            throw new IllegalArgumentException(
                    "You are already associated with a company.");
        }

        if (invitationCode == null || invitationCode.isBlank()) {
            throw new IllegalArgumentException("Invitation code is required.");
        }

        String code = invitationCode.trim().toUpperCase();

        Company company = companyRepository.findByInvitationCode(code)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid invitation code."));

        recruiter.setCompany(company);

        userRepository.save(recruiter);
    }


    // Create company and associate it with the recruiter
    @Transactional
    public Company createCompanyForRecruiter(
            Company company, User recruiter) {

        if (recruiter.getRole() != Role.RECRUITER) {
            throw new IllegalArgumentException(
                    "Only recruiters can create company profiles.");
        }

        if (recruiter.getCompany() != null) {
            throw new IllegalStateException(
                    "You are already associated with a company.");
        }

        String invitationCode;

        do {
            invitationCode = generateInvitationCode();

        } while (companyRepository.existsByInvitationCode(invitationCode));

        company.setInvitationCode(invitationCode);

        Company savedCompany = companyRepository.save(company);

        recruiter.setCompany(savedCompany);

        userRepository.save(recruiter);

        return savedCompany;
    }

    @Transactional
    public void updateCompanyLogo(
            String email, MultipartFile file) throws IOException {

        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Recruiter account not found."));

        if (recruiter.getRole() != Role.RECRUITER) {
            throw new IllegalArgumentException(
                    "Only recruiters can upload company logos.");
        }

        Company company = recruiter.getCompany();

        if (company == null) {
            throw new IllegalStateException(
                    "Please create a company profile first.");
        }

        // Save the new logo
        String newLogoPath = companyLogoService.uploadLogo(file);

        // Keep the old logo path temporarily
        String oldLogoPath = company.getCompanyLogoPath();

        try {
            company.setCompanyLogoPath(newLogoPath);
            companyRepository.save(company);

        } catch (RuntimeException exception) {

            // Remove the newly uploaded file if database update fails
            Files.deleteIfExists(Paths.get(newLogoPath));

            throw exception;
        }

        // Delete old logo only after successful database update
        if (oldLogoPath != null && !oldLogoPath.isBlank()) {

            Path storagePath = Paths.get("uploads/company-logos")
                    .toAbsolutePath().normalize();

            Path oldPath = Paths.get(oldLogoPath)
                    .toAbsolutePath().normalize();

            if (oldPath.startsWith(storagePath)) {
                Files.deleteIfExists(oldPath);
            }
        }
    }


    // Get company associated with a recruiter
    @Transactional
    public Optional<Company> getCompanyForRecruiter(String email) {

        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Recruiter not found."));

        if (recruiter.getRole() != Role.RECRUITER) {
            throw new IllegalArgumentException("User is not a recruiter.");
        }

        Company company = recruiter.getCompany();

        if (company != null &&
                (company.getInvitationCode() == null ||
                        company.getInvitationCode().isBlank())) {

            String code;

            do {
                code = generateInvitationCode();
            } while (companyRepository.existsByInvitationCode(code));

            company.setInvitationCode(code);
            companyRepository.save(company);
        }

        return Optional.ofNullable(company);
    }

    // Find company by ID
    public Optional<Company> getCompanyById(Long id) {
        return companyRepository.findById(id);
    }

    // Get all companies
    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    @Transactional
    public Company updateCompanyForRecruiter(
            String email, Company updatedCompany) {

        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Recruiter account not found."));

        if (recruiter.getRole() != Role.RECRUITER) {
            throw new IllegalArgumentException(
                    "Only recruiters can update company profiles.");
        }

        Company existingCompany = recruiter.getCompany();

        if (existingCompany == null) {
            throw new IllegalStateException(
                    "You are not associated with any company.");
        }

        existingCompany.setCompanyName(updatedCompany.getCompanyName());
        existingCompany.setIndustry(updatedCompany.getIndustry());
        existingCompany.setWebsite(updatedCompany.getWebsite());
        existingCompany.setDescription(updatedCompany.getDescription());
        existingCompany.setLocation(updatedCompany.getLocation());
        existingCompany.setCompanySize(updatedCompany.getCompanySize());
        existingCompany.setFoundedYear(updatedCompany.getFoundedYear());

        return companyRepository.save(existingCompany);
    }

}
