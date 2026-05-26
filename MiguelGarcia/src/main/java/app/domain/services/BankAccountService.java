package app.domain.services;

import app.domain.enums.AccountStatus;
import app.domain.exceptions.BusinessException;
import app.domain.exceptions.ConflictException;
import app.domain.exceptions.ResourceNotFoundException;
import app.domain.models.BankAccount;
import app.domain.models.BankProduct;
import app.domain.models.Client;
import app.domain.models.CompanyClient;
import app.domain.models.Loan;
import app.domain.models.NaturalClient;
import app.domain.models.User;
import app.domain.ports.in.BankProductInPort;
import app.domain.ports.out.BankProductPort;
import app.domain.ports.out.BankAccountPort;
import app.domain.ports.out.CompanyClientPort;
import app.domain.ports.out.LoanPort;
import app.domain.ports.out.NaturalClientPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BankAccountService implements BankProductInPort {

    private final BankAccountPort bankAccountPort;
    private final BankProductPort bankProductPort;
    private final NaturalClientPort naturalClientPort;
    private final CompanyClientPort companyClientPort;
    private final LoanPort loanPort;
    private final OperationLogService operationLogService;

    @Override
    @Transactional
    public void openNaturalClientBankAccount(BankAccount bankAccount, User requestingUser) {
        validateAccountRequest(bankAccount);

        NaturalClient client = naturalClientPort.findByDocumentNumber(
                bankAccount.getOwnerIdentification());

        if (client == null) {
            throw new ResourceNotFoundException("Natural client not found");
        }

        ValidateClientBlockedPolicy.validateNotBlocked(client);
        validateDuplicateAccount(bankAccount, client);
        prepareAccount(bankAccount);
        bankAccountPort.save(bankAccount);
        registerCreationLog(bankAccount, requestingUser, "Natural client bank account created");
    }

    @Override
    @Transactional
    public void openBusinessClientBankAccount(BankAccount bankAccount, User requestingUser) {
        validateAccountRequest(bankAccount);

        CompanyClient client = companyClientPort.findByDocumentNumber(
                bankAccount.getOwnerIdentification());

        if (client == null) {
            throw new ResourceNotFoundException("Business client not found");
        }

        ValidateClientBlockedPolicy.validateNotBlocked(client);
        validateDuplicateAccount(bankAccount, client);
        prepareAccount(bankAccount);
        bankAccountPort.save(bankAccount);
        registerCreationLog(bankAccount, requestingUser, "Business client bank account created");
    }

    @Override
    public void requestNaturalClientLoan(Loan loan, User requestingUser) {
        if (loan == null) {
            throw new BusinessException("La información del préstamo es obligatoria");
        }
        if (loan.getClientIdentification() == null || loan.getClientIdentification().isBlank()) {
            throw new BusinessException("La identificación del cliente es obligatoria");
        }

        if (requestingUser != null && "NATURAL_PERSON_CLIENT".equals(requestingUser.getRole())) {
            String requesterClientId = requestingUser.getRelatedClientId();
            if (requesterClientId == null || !requesterClientId.equals(loan.getClientIdentification())) {
                throw new SecurityException("No tiene permisos para solicitar un préstamo para otro cliente");
            }
        }

        NaturalClient client = naturalClientPort.findByDocumentNumber(loan.getClientIdentification());
        if (client == null) {
            throw new ResourceNotFoundException("Cliente natural no encontrado");
        }

        loan.setStatus(app.domain.enums.LoanStatus.PENDING);
        loanPort.save(loan);
    }

    @Override
    public void requestBusinessClientLoan(Loan loan, User requestingUser) {
        if (loan == null) {
            throw new BusinessException("La información del préstamo es obligatoria");
        }
        if (loan.getClientIdentification() == null || loan.getClientIdentification().isBlank()) {
            throw new BusinessException("La identificación del cliente es obligatoria");
        }

        if (requestingUser != null && "COMPANY_CLIENT".equals(requestingUser.getRole())) {
            String requesterClientId = requestingUser.getRelatedClientId();
            if (requesterClientId == null || !requesterClientId.equals(loan.getClientIdentification())) {
                throw new SecurityException("No tiene permisos para solicitar un préstamo para otra empresa");
            }
        }

        CompanyClient client = companyClientPort.findByDocumentNumber(loan.getClientIdentification());
        if (client == null) {
            throw new ResourceNotFoundException("Cliente empresa no encontrado");
        }

        loan.setStatus(app.domain.enums.LoanStatus.PENDING);
        loanPort.save(loan);
    }

    @Override
    public void createBankingProduct(BankProduct product, User requestingUser) {
        if (product == null) {
            throw new BusinessException("La información del producto es obligatoria");
        }

        if (product.getProductCode() == null || product.getProductCode().isBlank()) {
            throw new BusinessException("El código del producto es obligatorio");
        }

        if (product.getProductName() == null || product.getProductName().isBlank()) {
            throw new BusinessException("El nombre del producto es obligatorio");
        }

        if (product.getCategory() == null || product.getCategory().isBlank()) {
            throw new BusinessException("La categoría del producto es obligatoria");
        }

        if (bankProductPort.existsByProductCode(product.getProductCode())) {
            throw new ConflictException("Ya existe un producto con el código " + product.getProductCode());
        }

        bankProductPort.save(product);

        Map<String, Object> details = new HashMap<>();
        details.put("productCode", product.getProductCode());
        details.put("productName", product.getProductName());
        details.put("category", product.getCategory());
        details.put("requiresApproval", product.isRequiresApproval());

        operationLogService.logCreate(
                "PRODUCT",
                "Bank product created",
                "BankProduct",
                product.getProductCode(),
                details,
                requestingUser
        );
    }

    public BankAccount findAccountByNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BusinessException("El número de cuenta es obligatorio");
        }

        BankAccount account = bankAccountPort.findByAccountNumber(accountNumber);

        if (account == null) {
            throw new ResourceNotFoundException("Cuenta bancaria no encontrada");
        }

        return account;
    }

    public void updateAccountStatus(String accountNumber, AccountStatus status,
            User requestingUser) {
        BankAccount account = findAccountByNumber(accountNumber);
        String previousStatus = account.getAccountStatus();

        bankAccountPort.updateStatus(accountNumber, status);

        Map<String, Object> before = new HashMap<>();
        before.put("status", previousStatus);

        Map<String, Object> after = new HashMap<>();
        after.put("status", status.name());

        operationLogService.logUpdate("BANK_ACCOUNT", "Bank account status updated",
                "BankAccount", accountNumber, before, after, requestingUser);
    }

    public void updateBalance(String accountNumber, BigDecimal newBalance, User requestingUser) {
        if (newBalance == null) {
            throw new BusinessException("El saldo es obligatorio");
        }

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("El saldo no puede ser negativo");
        }

        BankAccount account = findAccountByNumber(accountNumber);
        BigDecimal previousBalance = account.getCurrentBalance();

        bankAccountPort.updateBalance(accountNumber, newBalance);

        Map<String, Object> before = new HashMap<>();
        before.put("balance", previousBalance);

        Map<String, Object> after = new HashMap<>();
        after.put("balance", newBalance);

        operationLogService.logUpdate("BANK_ACCOUNT", "Bank account balance updated",
                "BankAccount", accountNumber, before, after, requestingUser);
    }

    @Transactional(readOnly = true)
    public List<BankAccount> findAccountsByOwnerIdentification(String ownerIdentification) {
        if (ownerIdentification == null || ownerIdentification.isBlank()) {
            throw new BusinessException("La identificación del titular es obligatoria");
        }
        return bankAccountPort.findByOwnerIdentification(ownerIdentification);
    }

    private void validateAccountRequest(BankAccount account) {
        if (account == null) {
            throw new BusinessException("La información de la cuenta es obligatoria");
        }

        if (account.getOwnerIdentification() == null
                || account.getOwnerIdentification().isBlank()) {
            throw new BusinessException("La identificación del titular es obligatoria");
        }

        if (account.getAccountType() == null) {
            throw new BusinessException("El tipo de cuenta es obligatorio");
        }
    }

    private void validateDuplicateAccount(BankAccount newAccount, Client client) {
        List<BankAccount> accounts = bankAccountPort.findByClient(client);

        if (accounts == null || accounts.isEmpty()) return;

        for (BankAccount account : accounts) {
            if (account.getAccountType() == newAccount.getAccountType()) {
                if (!AccountStatus.BLOCKED.name().equals(account.getAccountStatus())) {
                    throw new ConflictException(
                            "El cliente ya tiene una cuenta activa de tipo "
                            + newAccount.getAccountType());
                }
            }
        }
    }

    private void prepareAccount(BankAccount account) {
        if (account.getCurrentBalance() == null) {
            account.setCurrentBalance(BigDecimal.ZERO);
        }

        account.setAccountNumber(generateAccountNumber());
        account.setAccountStatus(AccountStatus.ACTIVE.name());
        account.setOpeningDate(LocalDateTime.now());
    }

    private String generateAccountNumber() {
        for (int i = 0; i < 20; i++) {
            String candidate = "ACC-" + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 16)
                    .toUpperCase();

            if (!bankAccountPort.existsByAccountNumber(candidate)) {
                return candidate;
            }
        }

        throw new BusinessException("No fue posible generar un número de cuenta único");
    }

    private void registerCreationLog(BankAccount account, User requestingUser,
            String description) {
        Map<String, Object> details = new HashMap<>();
        details.put("accountNumber", account.getAccountNumber());
        details.put("accountType", account.getAccountType().name());
        details.put("ownerIdentification", account.getOwnerIdentification());
        details.put("initialBalance", account.getCurrentBalance());

        operationLogService.logCreate("BANK_ACCOUNT", description, "BankAccount",
                account.getAccountNumber(), details, requestingUser);
    }
}