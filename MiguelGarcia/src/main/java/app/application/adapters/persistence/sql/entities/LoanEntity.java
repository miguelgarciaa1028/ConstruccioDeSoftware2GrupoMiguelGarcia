package app.application.adapters.persistence.sql.entities;

import app.domain.enums.LoanStatus;
import app.domain.enums.LoanType;
import app.domain.models.Loan;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "loans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long loanId;
    private String loanType;
    private String clientIdentification;
    private Double requestedAmount;
    private Double approvedAmount;
    private Double interestRate;
    private Integer termMonths;
    private String status;
    private LocalDate approvalDate;
    private LocalDate disbursementDate;
    private String disbursementAccountNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_code")
    private BankProductEntity catalogProduct;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_account")
    private BankAccountEntity destinationBankAccount;

    public static LoanEntity fromDomain(Loan loan) {
        if (loan == null) return null;

        return LoanEntity.builder()
                .loanId(loan.getLoanId())
                .loanType(loan.getLoanType() != null ? loan.getLoanType().name() : null)
                .clientIdentification(loan.getClientIdentification())
                .requestedAmount(loan.getRequestedAmount())
                .approvedAmount(loan.getApprovedAmount())
                .interestRate(loan.getInterestRate())
                .termMonths(loan.getTermMonths())
                .status(loan.getStatus() != null ? loan.getStatus().name() : null)
                .approvalDate(loan.getApprovalDate())
                .disbursementDate(loan.getDisbursementDate())
                .disbursementAccountNumber(loan.getDisbursementAccountNumber())
                .catalogProduct(BankProductEntity.fromDomain(loan.getCatalogProduct()))
                .destinationBankAccount(BankAccountEntity.fromDomain(loan.getDestinationBankAccount()))
                .build();
    }

    public Loan toDomain() {
        Loan loan = Loan.builder()
                .loanId(loanId)
                .loanType(loanType != null ? LoanType.valueOf(loanType) : null)
                .clientIdentification(clientIdentification)
                .requestedAmount(requestedAmount != null ? requestedAmount : 0.0)
                .approvedAmount(approvedAmount != null ? approvedAmount : 0.0)
                .interestRate(interestRate != null ? interestRate : 0.0)
                .termMonths(termMonths != null ? termMonths : 0)
                .status(status != null ? LoanStatus.valueOf(status) : null)
                .approvalDate(approvalDate)
                .disbursementDate(disbursementDate)
                .disbursementAccountNumber(disbursementAccountNumber)
                .build();

        if (catalogProduct != null) loan.setCatalogProduct(catalogProduct.toDomain());
        if (destinationBankAccount != null) loan.setDestinationBankAccount(destinationBankAccount.toDomain());

        return loan;
    }
}