package app.domain.services;

import app.domain.models.Transfer;
import java.util.List;
import org.springframework.stereotype.Service;


@Service
public interface TransferService {
    Transfer createTransfer(Transfer transfer);
    List<Transfer> findAll();
    Transfer findById(String id);
    List<Transfer> findBySourceAccount(String sourceAccount);
    Transfer approveTransfer(String id, Integer step, String comments);
    Transfer rejectTransfer(String id, Integer step, String comments);
}