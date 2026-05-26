package app.domain.ports.out;
import app.domain.enums.TransferStatus;
import app.domain.models.Transfer;

import java.time.LocalDateTime;
import java.util.List;

public interface TransferPort {
    Transfer save(Transfer transfer);
    Transfer findById(long transferId);
    List<Transfer> findAll();
    List<Transfer> findByStatus(TransferStatus status);
    List<Transfer> findPendingExpired();
    void updateStatus(long transferId, TransferStatus status);
    void assignApprover(long transferId, long approverId);
    List<Transfer> findPendingOlderThan(LocalDateTime threshold);

}