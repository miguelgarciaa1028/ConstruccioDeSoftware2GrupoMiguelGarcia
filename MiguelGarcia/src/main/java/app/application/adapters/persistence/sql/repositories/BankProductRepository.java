package app.application.adapters.persistence.sql.repositories;

import app.application.adapters.persistence.sql.entities.BankProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BankProductRepository
        extends JpaRepository<BankProductEntity, String> {

    Optional<BankProductEntity> findByProductCode(String productCode);

    List<BankProductEntity> findByCategory(String category);

    boolean existsByProductCode(String productCode);

    void deleteByProductCode(String productCode);
}