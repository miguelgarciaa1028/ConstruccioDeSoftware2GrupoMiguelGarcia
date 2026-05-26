package app.application.adapters.persistence.sql.adapters;

import app.domain.enums.AccountStatus;
import app.domain.models.BankAccount;
import app.domain.models.Client;
import app.domain.ports.out.BankAccountPort;
import app.application.adapters.persistence.sql.entities.BankAccountEntity;
import app.application.adapters.persistence.sql.repositories.BankAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BankAccountPersistenceAdapter implements BankAccountPort {

    private final BankAccountRepository repository;

    @Override
    public boolean existsByAccountNumber(String accountNumber) {
        return repository.existsByAccountNumber(accountNumber);
    }

    @Override
    public void save(BankAccount bankAccount) {
        BankAccountEntity entity = BankAccountEntity.fromDomain(bankAccount);
        if (entity == null) throw new IllegalArgumentException("Los datos de la cuenta bancaria no pueden ser nulos");
        repository.save(entity);
    }

    @Override
    public BankAccount findByAccountNumber(String accountNumber) {
        return repository.findByAccountNumber(accountNumber)
                .map(BankAccountEntity::toDomain)
                .orElse(null);
    }

    @Override
    public List<BankAccount> findByOwnerIdentification(String ownerIdentification) {
        return repository.findByOwnerIdentification(ownerIdentification)
                .stream()
                .map(BankAccountEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<BankAccount> findByClient(Client client) {
        return repository.findByOwnerIdentification(client.getDocumentNumber())
                .stream()
                .map(BankAccountEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void updateBalance(String accountNumber, BigDecimal newBalance) {
        BankAccountEntity entity = repository.findByAccountNumber(accountNumber).orElseThrow();
        entity.setCurrentBalance(newBalance);
        repository.save(entity);
    }

    @Override
    public void updateStatus(String accountNumber, AccountStatus status) {
        BankAccountEntity entity = repository.findByAccountNumber(accountNumber).orElseThrow();
        entity.setAccountStatus(status.name());
        repository.save(entity);
    }
}