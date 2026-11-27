
package org.example.repository;

import org.example.entity.Company;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    boolean existsByInvitationCode(String invitationCode);
    Optional<Company> findByInvitationCode(String invitationCode);
}
