package app.domain.ports.in;


import app.domain.exceptions.BusinessException;
import app.domain.enums.LoanStatus;
import app.domain.models.Loan;
import app.domain.models.User;

import java.util.List;

public interface LoanApprovalInPort {
    void approveLoan(Loan loan, User analyst) throws BusinessException;
    void rejectLoan(Loan loan, User analyst) throws BusinessException;
    void disburseLoan(Loan loan, User analyst) throws BusinessException;
    List<Loan> findAllLoans();
    Loan findLoanById(long loanId);
    List<Loan> findLoansByStatus(LoanStatus status);
}