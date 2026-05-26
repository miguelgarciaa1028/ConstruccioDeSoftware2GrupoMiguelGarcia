package app.infrastructure;

import app.domain.enums.TransferStatus;
import app.domain.models.OperationLog;
import app.domain.models.Transfer;
import app.domain.ports.out.OperationLogPort;
import app.domain.ports.out.TransferPort;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class TransferExpirationScheduler {

    private final TransferPort transferPort;
    private final OperationLogPort logPort;

    @Value("${app.transfer.pending-expiration-minutes:60}")
    private long pendingExpirationMinutes;

    @Scheduled(fixedRate = 60000)
    public void expireStaleTransfers() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(pendingExpirationMinutes);
        List<Transfer> pending = transferPort.findPendingOlderThan(threshold);

        for (Transfer transfer : pending) {
            transfer.setStatus(TransferStatus.EXPIRED);
            transferPort.save(transfer);

            OperationLog log = new OperationLog();
            log.setOperationType("TRANSFERENCIA_VENCIDA");
            log.setOperationDate(LocalDateTime.now());
            log.setUserId(0);
            log.setUserRole("SYSTEM");
            log.setAffectedProductId(String.valueOf(transfer.getTransferId()));
            log.setDetails(Map.of(
                "motivo", "Transferencia vencida por tiempo de espera superado",
                "minutosEspera", pendingExpirationMinutes
            ));
            logPort.save(log);
        }
    }
}
