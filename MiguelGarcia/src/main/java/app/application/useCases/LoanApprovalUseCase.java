package app.application.useCases;

import app.domain.models.Loan;
import app.domain.models.User;
import app.domain.enums.LoanStatus;
import app.domain.ports.in.LoanApprovalInPort;
import app.domain.ports.out.LoanPort;
import app.domain.ports.out.BankAccountPort;
import app.domain.ports.out.OperationLogPort;
import app.domain.ports.out.UserPort;
import app.infrastructure.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LoanApprovalUseCase implements LoanApprovalInPort {

    private final LoanPort loanPort;
    private final BankAccountPort bankAccountPort;
    private final OperationLogPort operationLogPort;
    private final UserPort userPort;

    @Override
    public void approveLoan(Loan loan, User analyst) {
        Loan existing = loanPort.findById(loan.getLoanId());
        if (existing == null) {
            throw new IllegalArgumentException("Préstamo no encontrado");
        }
        existing.setStatus(LoanStatus.APPROVED);
        existing.setApprovedAmount(loan.getApprovedAmount());
        existing.setApprovalDate(LocalDate.now());
        loanPort.update(existing);

        Map<String, Object> details = new HashMap<>();
        details.put("loanId", existing.getLoanId());
        details.put("approvedAmount", existing.getApprovedAmount());
        details.put("status", existing.getStatus());

        operationLogPort.save(app.domain.models.OperationLog.builder()
                .operationType("PRESTAMO_APROBADO")
                .operationDate(LocalDateTime.now())
                .userId(analyst != null ? analyst.getUserId() : 0)
                .userRole(analyst != null ? analyst.getRole() : "SYSTEM")
                .affectedProductId(String.valueOf(existing.getLoanId()))
                .details(details)
                .build());
    }

    @Override
    public void rejectLoan(Loan loan, User analyst) {
        Loan existing = loanPort.findById(loan.getLoanId());
        if (existing == null) {
            throw new IllegalArgumentException("Préstamo no encontrado");
        }
        existing.setStatus(LoanStatus.REJECTED);
        existing.setApprovalDate(LocalDate.now());
        loanPort.update(existing);

        Map<String, Object> details = new HashMap<>();
        details.put("loanId", existing.getLoanId());
        details.put("status", existing.getStatus());

        operationLogPort.save(app.domain.models.OperationLog.builder()
                .operationType("PRESTAMO_RECHAZADO")
                .operationDate(LocalDateTime.now())
                .userId(analyst != null ? analyst.getUserId() : 0)
                .userRole(analyst != null ? analyst.getRole() : "SYSTEM")
                .affectedProductId(String.valueOf(existing.getLoanId()))
                .details(details)
                .build());
    }

    @Override
    @Transactional
    public void disburseLoan(Loan loan, User analyst) {
        Loan existing = loanPort.findById(loan.getLoanId());
        if (existing == null) {
            throw new IllegalArgumentException("Préstamo no encontrado");
        }
        if (existing.getStatus() != LoanStatus.APPROVED) {
            throw new IllegalStateException("El préstamo no está aprobado para desembolso");
        }

        String destinationAccount = existing.getDisbursementAccountNumber();
        if (destinationAccount == null || destinationAccount.isBlank()) {
            throw new IllegalArgumentException("Cuenta destino de desembolso no especificada");
        }

        var account = bankAccountPort.findByAccountNumber(destinationAccount);
        if (account == null) {
            throw new IllegalArgumentException("Cuenta destino no encontrada");
        }

        if (account.getAccountStatus() == null || !app.domain.enums.AccountStatus.ACTIVE.name().equals(account.getAccountStatus())) {
            throw new IllegalStateException("La cuenta destino no está activa");
        }

        BigDecimal prevBalance = account.getCurrentBalance() == null ? BigDecimal.ZERO : account.getCurrentBalance();
        BigDecimal amount = BigDecimal.valueOf(existing.getApprovedAmount());
        bankAccountPort.updateBalance(destinationAccount, prevBalance.add(amount));

        existing.setStatus(LoanStatus.DISBURSED);
        existing.setDisbursementDate(LocalDate.now());
        loanPort.update(existing);

        String username = SecurityUtil.getCurrentUsername();
        var actingUser = userPort.findByUsername(username);
        int userId = actingUser != null ? actingUser.getUserId() : 0;
        String role = SecurityUtil.getCurrentRole();

        Map<String, Object> details = new HashMap<>();
        details.put("monto", amount);
        details.put("saldoAntesDestino", prevBalance);
        details.put("saldoDespuesDestino", prevBalance.add(amount));
        details.put("cuentaDestino", destinationAccount);

        app.domain.models.OperationLog log = app.domain.models.OperationLog.builder()
                .operationType("PRESTAMO_DESEMBOLSADO")
                .operationDate(LocalDateTime.now())
                .userId(userId)
                .userRole(role)
                .affectedProductId(String.valueOf(existing.getLoanId()))
                .details(details)
                .build();
        operationLogPort.save(log);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Loan> findAllLoans() {
        return loanPort.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Loan findLoanById(long loanId) {
        return loanPort.findById(loanId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Loan> findLoansByStatus(LoanStatus status) {
        return loanPort.findByStatus(status);
    }


}