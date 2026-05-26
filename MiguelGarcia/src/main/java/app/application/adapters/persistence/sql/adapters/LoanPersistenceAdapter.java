package app.application.adapters.persistence.sql.adapters;

import app.domain.enums.LoanStatus;
import app.domain.models.Client;
import app.domain.models.Loan;
import app.domain.ports.out.LoanPort;
import app.application.adapters.persistence.sql.entities.LoanEntity;
import app.application.adapters.persistence.sql.repositories.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class LoanPersistenceAdapter implements LoanPort {

    private final LoanRepository repository;

    @Override
    public void save(Loan loan) {
        LoanEntity entity = LoanEntity.fromDomain(loan);
        if (entity == null) throw new IllegalArgumentException("Los datos del préstamo no pueden ser nulos");
        repository.save(entity);
    }

    @Override
    public void update(Loan loan) {
        LoanEntity entity = LoanEntity.fromDomain(loan);
        if (entity == null) throw new IllegalArgumentException("Los datos del préstamo no pueden ser nulos");
        repository.save(entity);
    }

    @Override
    public Loan findById(long loanId) {
        return repository.findById(loanId)
                .map(LoanEntity::toDomain)
                .orElse(null);
    }

    @Override
    public List<Loan> findAll() {
        return repository.findAll()
                .stream()
                .map(LoanEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Loan> findByStatus(LoanStatus status) {
        return repository.findByStatus(status.name())
                .stream()
                .map(LoanEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Loan> findByClient(Client client) {
        return repository.findByClientIdentification(client.getDocumentNumber())
                .stream()
                .map(LoanEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void updateStatus(long loanId, LoanStatus status) {
        LoanEntity entity = repository.findById(loanId).orElseThrow();
        entity.setStatus(status.name());
        repository.save(entity);
    }

    @Override
    public void updateApprovedAmountAndRate(long loanId, BigDecimal approvedAmount,
            BigDecimal interestRate) {
        LoanEntity entity = repository.findById(loanId).orElseThrow();
        entity.setApprovedAmount(approvedAmount.doubleValue());
        entity.setInterestRate(interestRate.doubleValue());
        repository.save(entity);
    }
}