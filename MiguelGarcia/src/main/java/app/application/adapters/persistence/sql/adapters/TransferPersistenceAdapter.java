package app.application.adapters.persistence.sql.adapters;

import app.domain.enums.TransferStatus;
import app.domain.models.Transfer;
import app.domain.ports.out.TransferPort;
import app.application.adapters.persistence.sql.entities.TransferEntity;
import app.application.adapters.persistence.sql.repositories.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TransferPersistenceAdapter implements TransferPort {

    private final TransferRepository repository;

    @Override
    public Transfer save(Transfer transfer) {
        TransferEntity entity = TransferEntity.fromDomain(transfer);
        if (entity == null) throw new IllegalArgumentException("Los datos de la transferencia no pueden ser nulos");
        TransferEntity saved = repository.save(entity);
        return saved.toDomain();
    }

    @Override
    public Transfer findById(long transferId) {
        Optional<TransferEntity> entity = repository.findById(transferId);
        return entity.map(TransferEntity::toDomain).orElse(null);
    }

    @Override
    public List<Transfer> findAll() {
        return repository.findAll()
                .stream()
                .map(TransferEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Transfer> findByStatus(TransferStatus status) {
        return repository.findByStatus(status)
                .stream()
                .map(TransferEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Transfer> findPendingExpired() {
        return repository.findPendingExpired()
                .stream()
                .map(TransferEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void updateStatus(long transferId, TransferStatus status) {
        TransferEntity entity = repository.findById(transferId).orElseThrow();
        entity.setStatus(status);
        repository.save(entity);
    }

    @Override
    public void assignApprover(long transferId, long approverId) {
        TransferEntity entity = repository.findById(transferId).orElseThrow();
        entity.setApprovedByUserId(approverId);
        repository.save(entity);
    }

    @Override
    public List<Transfer> findPendingOlderThan(LocalDateTime threshold) {
        return repository.findByCreationDateBeforeAndStatus(threshold, TransferStatus.PENDING)
                .stream()
                .map(TransferEntity::toDomain)
                .collect(Collectors.toList());
    }
}