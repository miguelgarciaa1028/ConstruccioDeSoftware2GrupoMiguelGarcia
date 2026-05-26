package app.domain.ports.out;
import app.domain.enums.LoanStatus;
import app.domain.models.Client;
import app.domain.models.Loan;

import java.math.BigDecimal;
import java.util.List;

public interface LoanPort {
    void save(Loan loan);
    void update(Loan loan);
    Loan findById(long loanId);
    List<Loan> findAll();
    List<Loan> findByStatus(LoanStatus status);
    List<Loan> findByClient(Client client);
    void updateStatus(long loanId, LoanStatus status);
    void updateApprovedAmountAndRate(long loanId, BigDecimal approvedAmount, BigDecimal interestRate);
}