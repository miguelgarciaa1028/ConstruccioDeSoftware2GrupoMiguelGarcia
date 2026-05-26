package app.domain.ports.in;

import app.domain.models.Transfer;
import app.domain.models.User;

import java.util.List;

public interface TransferInPort {
    void createTransfer(Transfer transfer, User requestingUser);
    void approveTransfer(int transferId, User supervisor);
    void rejectTransfer(int transferId, User supervisor);
    void expirePendingTransfers(User systemUser);
    List<Transfer> findAllTransfers();
    Transfer findTransferById(long transferId);
    List<Transfer> findPendingTransfers();
}
 