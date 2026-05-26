package app.domain.services;
import app.domain.models.BankAccount;
import app.domain.ports.out.BankAccountPort;
import app.domain.enums.AccountStatus;
import app.domain.exceptions.BusinessException;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final BankAccountPort bankAccountPort;

    public AccountService(BankAccountPort bankAccountPort) {
        this.bankAccountPort = bankAccountPort;
    }

    public BankAccount requireActiveAccount(String accountNumber) {

        BankAccount account =
                bankAccountPort.findByAccountNumber(accountNumber);

        if (account == null) {
            throw new BusinessException(
                    "Cuenta no encontrada");
        }

        if (!AccountStatus.ACTIVE.name()
                .equals(account.getAccountStatus())) {

            throw new BusinessException(
                    "La cuenta debe estar activa");
        }

        return account;
    }

    public void transfer(
            String sourceAccount,
            String destinationAccount,
            BigDecimal amount) {

        BankAccount source =
                requireActiveAccount(sourceAccount);

        BankAccount destination =
                requireActiveAccount(destinationAccount);

        if (source.getCurrentBalance().compareTo(amount) < 0) {
            throw new BusinessException(
                    "Saldo insuficiente");
        }

        bankAccountPort.updateBalance(
                sourceAccount,
                source.getCurrentBalance().subtract(amount));

        bankAccountPort.updateBalance(
                destinationAccount,
                destination.getCurrentBalance().add(amount));
    }
}