package app.application.adapters.persistence.sql.repositories;

import app.application.adapters.persistence.sql.entities.CompanyClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyClientRepository
        extends JpaRepository<CompanyClientEntity, Long> {

    Optional<CompanyClientEntity> findByDocumentNumber(String documentNumber);

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);
}