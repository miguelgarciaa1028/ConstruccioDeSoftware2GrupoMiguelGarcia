package app.application.useCases;

import app.domain.enums.AccountStatus;
import app.domain.enums.TransferStatus;
import app.domain.models.Transfer;
import app.domain.models.User;
import app.domain.ports.in.TransferInPort;
import app.domain.ports.out.BankAccountPort;
import app.domain.ports.out.CompanyClientPort;
import app.domain.ports.out.OperationLogPort;
import app.domain.ports.out.TransferPort;
import app.domain.ports.out.UserPort;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import app.infrastructure.security.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TransferUseCase implements TransferInPort {

    private static final String DETAIL_TRANSFER_ID = "transferId";
    private static final String DETAIL_STATUS = "status";
    private static final String SYSTEM_ROLE = "SYSTEM";

    private final TransferPort transferPort;
    private final BankAccountPort bankAccountPort;
    private final CompanyClientPort companyClientPort;
    private final OperationLogPort operationLogPort;
    private final UserPort userPort;

    @Value("${app.transfer.company-approval-threshold:1000000}")
    private BigDecimal companyApprovalThreshold;

    @Value("${app.transfer.pending-expiration-minutes:60}")
    private long pendingExpirationMinutes;

    @Override
    public void createTransfer(Transfer transfer, User user) {
        transfer.setCreationDate(LocalDateTime.now());

        // determine owner type by checking the source account's owner
        if (transfer.getSourceAccountNumber() != null) {
            var sourceAccount = bankAccountPort.findByAccountNumber(transfer.getSourceAccountNumber());
            // enforce ownership: if the requester is a client, they must be owner of the source account
            if (user != null && ("NATURAL_PERSON_CLIENT".equals(user.getRole()) || "COMPANY_CLIENT".equals(user.getRole()))) {
                String requesterClientId = user.getRelatedClientId();
                String ownerId = sourceAccount != null ? sourceAccount.getOwnerIdentification() : null;
                if (ownerId == null || requesterClientId == null || !ownerId.equals(requesterClientId)) {
                    throw new SecurityException("No tiene permisos sobre la cuenta origen");
                }
            }
            boolean isCompany = false;
            if (sourceAccount != null && sourceAccount.getOwnerIdentification() != null) {
                isCompany = companyClientPort.existsByDocumentNumber(sourceAccount.getOwnerIdentification());
            }

            if (isCompany && transfer.getAmount() != null
                    && transfer.getAmount().compareTo(companyApprovalThreshold) > 0) {
                transfer.setStatus(TransferStatus.PENDING);
            } else {
                transfer.setStatus(TransferStatus.EXECUTED);
                // Execute direct transfer: move funds immediately
                executeDirectTransfer(transfer, user);
            }
        } else {
            transfer.setStatus(TransferStatus.PENDING);
        }

        transferPort.save(transfer);

        Map<String, Object> details = new HashMap<>();
        details.put(DETAIL_TRANSFER_ID, transfer.getTransferId());
        details.put("sourceAccountNumber", transfer.getSourceAccountNumber());
        details.put("destinationAccountNumber", transfer.getDestinationAccountNumber());
        details.put("amount", transfer.getAmount());
        details.put(DETAIL_STATUS, transfer.getStatus());

        operationLogPort.save(app.domain.models.OperationLog.builder()
                .operationType("TRANSFERENCIA_CREADA")
                .operationDate(LocalDateTime.now())
                .userId(user != null ? user.getUserId() : 0)
                .userRole(user != null ? user.getRole() : SYSTEM_ROLE)
                .affectedProductId(String.valueOf(transfer.getTransferId()))
                .details(details)
                .build());
    }

    private void executeDirectTransfer(Transfer transfer, User user) {
        String sourceAcc = transfer.getSourceAccountNumber();
        String destAcc = transfer.getDestinationAccountNumber();
        BigDecimal amount = transfer.getAmount();

        var source = bankAccountPort.findByAccountNumber(sourceAcc);
        var dest = bankAccountPort.findByAccountNumber(destAcc);

        if (source == null) throw new IllegalArgumentException("Cuenta origen no encontrada");
        if (dest == null) throw new IllegalArgumentException("Cuenta destino no encontrada");

        if (source.getAccountStatus() == null || !AccountStatus.ACTIVE.name().equals(source.getAccountStatus())) {
            throw new IllegalStateException("La cuenta origen no está activa");
        }

        if (dest.getAccountStatus() == null || !AccountStatus.ACTIVE.name().equals(dest.getAccountStatus())) {
            throw new IllegalStateException("La cuenta destino no está activa");
        }

        if (source.getCurrentBalance() == null || source.getCurrentBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Fondos insuficientes en la cuenta origen");
        }

        // perform debit and credit by updating balances
        BigDecimal sourcePrev = source.getCurrentBalance();
        BigDecimal destPrev = dest.getCurrentBalance() == null ? BigDecimal.ZERO : dest.getCurrentBalance();

        bankAccountPort.updateBalance(sourceAcc, sourcePrev.subtract(amount));
        bankAccountPort.updateBalance(destAcc, destPrev.add(amount));

        // Log direct transfer execution
        Map<String, Object> details = new HashMap<>();
        details.put("monto", amount);
        details.put("saldoAntesOrigen", sourcePrev);
        details.put("saldoDespuesOrigen", sourcePrev.subtract(amount));
        details.put("saldoAntesDestino", destPrev);
        details.put("saldoDespuesDestino", destPrev.add(amount));
        details.put("cuentaOrigen", sourceAcc);
        details.put("cuentaDestino", destAcc);

        app.domain.models.OperationLog log = app.domain.models.OperationLog.builder()
                .operationType("TRANSFERENCIA_EJECUTADA_DIRECTA")
                .operationDate(LocalDateTime.now())
                .userId(user != null ? user.getUserId() : 0)
                .userRole(user != null ? user.getRole() : SYSTEM_ROLE)
                .affectedProductId(String.valueOf(transfer.getTransferId()))
                .details(details)
                .build();

        operationLogPort.save(log);
    }

    @Override
    @Transactional
    public void approveTransfer(int transferId, User supervisor) {
        Transfer transfer = transferPort.findById(transferId);
        if (transfer == null) {
            throw new IllegalArgumentException("Transferencia no encontrada");
        }

        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new IllegalStateException("La transferencia no está en estado pendiente");
        }

        String sourceAcc = transfer.getSourceAccountNumber();
        String destAcc = transfer.getDestinationAccountNumber();
        BigDecimal amount = transfer.getAmount();

        var source = bankAccountPort.findByAccountNumber(sourceAcc);
        var dest = bankAccountPort.findByAccountNumber(destAcc);

        if (source == null) throw new IllegalArgumentException("Cuenta origen no encontrada");
        if (dest == null) throw new IllegalArgumentException("Cuenta destino no encontrada");

        if (source.getAccountStatus() == null || !AccountStatus.ACTIVE.name().equals(source.getAccountStatus())) {
            throw new IllegalStateException("La cuenta origen no está activa");
        }

        if (dest.getAccountStatus() == null || !AccountStatus.ACTIVE.name().equals(dest.getAccountStatus())) {
            throw new IllegalStateException("La cuenta destino no está activa");
        }

        if (source.getCurrentBalance() == null || source.getCurrentBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Fondos insuficientes en la cuenta origen");
        }

        // perform debit and credit by updating balances via port
        BigDecimal sourcePrev = source.getCurrentBalance();
        BigDecimal destPrev = dest.getCurrentBalance() == null ? BigDecimal.ZERO : dest.getCurrentBalance();

        bankAccountPort.updateBalance(sourceAcc, sourcePrev.subtract(amount));
        bankAccountPort.updateBalance(destAcc, destPrev.add(amount));

        transferPort.assignApprover(transferId, supervisor.getId());
        transferPort.updateStatus(transferId, TransferStatus.EXECUTED);

        // build operation log
        String username = SecurityUtil.getCurrentUsername();
        var actingUser = userPort.findByUsername(username);
        int userId = actingUser != null ? actingUser.getUserId() : 0;
        String role = SecurityUtil.getCurrentRole();

        Map<String, Object> details = new HashMap<>();
        details.put("monto", amount);
        details.put("saldoAntesOrigen", sourcePrev);
        details.put("saldoDespuesOrigen", sourcePrev.subtract(amount));
        details.put("saldoAntesDestino", destPrev);
        details.put("saldoDespuesDestino", destPrev.add(amount));
        details.put("cuentaOrigen", sourceAcc);
        details.put("cuentaDestino", destAcc);

        app.domain.models.OperationLog log = app.domain.models.OperationLog.builder()
                .operationType("TRANSFERENCIA_EJECUTADA")
                .operationDate(LocalDateTime.now())
                .userId(userId)
                .userRole(role)
                .affectedProductId(String.valueOf(transferId))
                .details(details)
                .build();

        operationLogPort.save(log);
    }

    @Override
    public void rejectTransfer(int transferId, User supervisor) {
        transferPort.updateStatus(transferId, TransferStatus.REJECTED);
        transferPort.assignApprover(transferId, supervisor.getId());

        Map<String, Object> details = new HashMap<>();
        details.put(DETAIL_TRANSFER_ID, transferId);
        details.put(DETAIL_STATUS, TransferStatus.REJECTED);

        operationLogPort.save(app.domain.models.OperationLog.builder()
                .operationType("TRANSFERENCIA_RECHAZADA")
                .operationDate(LocalDateTime.now())
                .userId(supervisor.getUserId())
                .userRole(supervisor.getRole())
                .affectedProductId(String.valueOf(transferId))
                .details(details)
                .build());
    }

    @Override
    public void expirePendingTransfers(User systemUser) {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(pendingExpirationMinutes);
        List<Transfer> expired = transferPort.findPendingOlderThan(threshold);
        for (Transfer t : expired) {
            transferPort.updateStatus(t.getTransferId(), TransferStatus.EXPIRED);

            Map<String, Object> details = new HashMap<>();
            details.put(DETAIL_TRANSFER_ID, t.getTransferId());
            details.put(DETAIL_STATUS, TransferStatus.EXPIRED);

            operationLogPort.save(app.domain.models.OperationLog.builder()
                    .operationType("TRANSFERENCIA_EXPIRADA")
                    .operationDate(LocalDateTime.now())
                    .userId(systemUser != null ? systemUser.getUserId() : 0)
                    .userRole(systemUser != null ? systemUser.getRole() : SYSTEM_ROLE)
                    .affectedProductId(String.valueOf(t.getTransferId()))
                    .details(details)
                    .build());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transfer> findAllTransfers() {
        return transferPort.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Transfer findTransferById(long transferId) {
        return transferPort.findById(transferId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transfer> findPendingTransfers() {
        return transferPort.findByStatus(TransferStatus.PENDING);
    }
}