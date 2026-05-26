package app.domain.models;

import app.domain.enums.AccountType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankAccount {

    private String accountNumber;

    private AccountType accountType;

    private String ownerIdentification;

    private String currency;

    private BigDecimal currentBalance;

    private String accountStatus;

    private LocalDateTime openingDate;

    private BankProduct catalogProduct;
}