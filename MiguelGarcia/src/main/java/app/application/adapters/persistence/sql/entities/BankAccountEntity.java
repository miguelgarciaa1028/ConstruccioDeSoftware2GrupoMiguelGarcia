package app.application.adapters.persistence.sql.entities;

import app.domain.enums.AccountType;
import app.domain.models.BankAccount;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bank_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankAccountEntity {

    @Id
    @Column(length = 50)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    private AccountType accountType;

    @Column(nullable = false)
    private String ownerIdentification;

    private String currency;

    @Column(precision = 19, scale = 2)
    private BigDecimal currentBalance;

    private String accountStatus;

    private LocalDateTime openingDate;

    public static BankAccountEntity fromDomain(BankAccount account) {
        if (account == null) {
            return null;
        }

        return BankAccountEntity.builder()
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .ownerIdentification(account.getOwnerIdentification())
                .currency(account.getCurrency())
                .currentBalance(account.getCurrentBalance())
                .accountStatus(account.getAccountStatus())
                .openingDate(account.getOpeningDate())
                .build();
    }

    public BankAccount toDomain() {
        return BankAccount.builder()
                .accountNumber(accountNumber)
                .accountType(accountType)
                .ownerIdentification(ownerIdentification)
                .currency(currency)
                .currentBalance(currentBalance)
                .accountStatus(accountStatus)
                .openingDate(openingDate)
                .build();
    }
}