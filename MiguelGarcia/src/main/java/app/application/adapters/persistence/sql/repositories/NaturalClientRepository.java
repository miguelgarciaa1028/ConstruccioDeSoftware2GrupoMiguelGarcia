package app.application.adapters.persistence.sql.repositories;

import app.application.adapters.persistence.sql.entities.NaturalClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NaturalClientRepository
        extends JpaRepository<NaturalClientEntity, Long> {

    Optional<NaturalClientEntity> findByDocumentNumber(String documentNumber);

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);
}