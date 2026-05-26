package app.application.adapters.persistence.sql.repositories;

import app.application.adapters.persistence.sql.entities.LoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanRepository
        extends JpaRepository<LoanEntity, Long> {

    Optional<LoanEntity> findByLoanId(Integer loanId);

    List<LoanEntity> findByClientIdentification(String clientIdentification);

    List<LoanEntity> findByStatus(String status);
}