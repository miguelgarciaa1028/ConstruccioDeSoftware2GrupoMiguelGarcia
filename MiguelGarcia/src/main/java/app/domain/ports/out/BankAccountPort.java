package app.domain.ports.out;
import java.math.BigDecimal;
import java.util.List;

import app.domain.enums.AccountStatus;
import app.domain.models.BankAccount;
import app.domain.models.Client;

public interface BankAccountPort {
    boolean existsByAccountNumber(String accountNumber);
    void save(BankAccount bankAccount);
    BankAccount findByAccountNumber(String accountNumber);
    List<BankAccount> findByOwnerIdentification(String ownerIdentification);
    List<BankAccount> findByClient(Client client);
    void updateBalance(String accountNumber, BigDecimal newBalance);
    void updateStatus(String accountNumber, AccountStatus status);
}
