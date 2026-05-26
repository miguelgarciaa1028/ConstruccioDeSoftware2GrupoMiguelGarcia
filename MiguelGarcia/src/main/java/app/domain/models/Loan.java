package app.domain.models;

import app.domain.enums.LoanStatus;
import app.domain.enums.LoanType;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Loan {

    private Long loanId;

    private LoanType loanType;

    private String clientIdentification;

    private double requestedAmount;
    private double approvedAmount;
    private double interestRate;

    private int termMonths;

    private LoanStatus status;

    private LocalDate approvalDate;
    private LocalDate disbursementDate;

    private String disbursementAccountNumber;

    private BankProduct catalogProduct;

    private Client client;

    private BankAccount destinationBankAccount;
}