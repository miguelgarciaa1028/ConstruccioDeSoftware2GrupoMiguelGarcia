package app.application.adapters.api.mappers;

import app.application.adapters.api.request.BankAccountRequest;
import app.domain.enums.AccountType;
import app.domain.models.BankAccount;

import java.math.BigDecimal;

public final class BankAccountMapper {

    private BankAccountMapper() {}

    public static BankAccount toDomain(BankAccountRequest req) {
        if (req == null) return null;
        return BankAccount.builder()
                .ownerIdentification(req.getOwnerIdentification())
                .accountType(req.getAccountType() == null ? null : AccountType.valueOf(req.getAccountType()))
                .currency(req.getCurrency())
                .currentBalance(req.getInitialBalance() == null ? BigDecimal.ZERO : req.getInitialBalance())
                .build();
    }
}

