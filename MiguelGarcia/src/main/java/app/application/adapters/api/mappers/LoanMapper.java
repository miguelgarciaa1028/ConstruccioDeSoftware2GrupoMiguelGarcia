package app.application.adapters.api.mappers;

import app.application.adapters.api.request.ApproveLoanRequest;
import app.application.adapters.api.request.DisburseLoanRequest;
import app.application.adapters.api.request.RejectLoanRequest;
import app.application.adapters.api.request.LoanRequest;
import app.domain.enums.LoanType;
import app.domain.models.Loan;

public final class LoanMapper {

    private LoanMapper() {}

    public static Loan toDomain(ApproveLoanRequest req) {
        if (req == null) return null;
        return Loan.builder()
                .loanId((long) req.getLoanId())
                .approvedAmount(req.getApprovedAmount())
                .interestRate(req.getInterestRate())
                .build();
    }

    public static Loan toDomain(DisburseLoanRequest req) {
        if (req == null) return null;
        return Loan.builder()
                .loanId((long) req.getLoanId())
                .build();
    }

    public static Loan toDomain(RejectLoanRequest req) {
        if (req == null) return null;
        return Loan.builder()
                .loanId((long) req.getLoanId())
                .build();
    }

    public static Loan toDomain(LoanRequest req) {
        if (req == null) return null;
        String disbursementAccount = req.getDisbursementAccountNumber();
        if (disbursementAccount == null || disbursementAccount.isBlank()) {
            disbursementAccount = req.getDestinationAccountNumber();
        }
        return Loan.builder()
                .loanType(req.getLoanType() == null ? null : LoanType.valueOf(req.getLoanType()))
                .clientIdentification(req.getClientIdentification())
                .requestedAmount(req.getRequestedAmount())
                .termMonths(req.getTermMonths())
                .disbursementAccountNumber(disbursementAccount)
                .build();
    }
}

