package app.application.adapters.api.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class BankAccountResponse {

    private String accountNumber;
    private String accountType;
    private String ownerIdentification;
    private String currency;
    private BigDecimal currentBalance;
    private String accountStatus;
    private LocalDateTime openingDate;

}