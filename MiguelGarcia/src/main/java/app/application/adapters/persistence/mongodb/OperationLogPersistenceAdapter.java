package app.application.adapters.persistence.mongodb;

import app.application.adapters.persistence.mongodb.Document.OperationLogDocument;
import app.application.adapters.persistence.mongodb.repositories.OperationLogMongoRepository;
import app.domain.models.OperationLog;
import app.domain.ports.out.OperationLogPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OperationLogPersistenceAdapter implements OperationLogPort {

    private final OperationLogMongoRepository repository;

    @Override
    public void save(OperationLog operationLog) {
        OperationLogDocument document = toDocument(operationLog);
        if (document == null) throw new IllegalArgumentException("Los datos de la bitácora no pueden ser nulos");
        repository.save(document);
    }

    @Override
    public List<OperationLog> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<OperationLog> findByUserName(String userName) {
        return List.of();
    }

    @Override
    public List<OperationLog> findByEntityId(String entityId) {
        return repository.findByAffectedProductId(entityId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<OperationLog> findByAction(String action) {
        return repository.findByOperationType(action)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<OperationLog> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return repository.findByOperationDateBetween(startDate, endDate)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<OperationLog> findByUserId(int userId) {
        return repository.findByUserId(userId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<OperationLog> findByAffectedProductId(String productId) {
        return repository.findByAffectedProductId(productId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private OperationLogDocument toDocument(OperationLog log) {
        if (log == null) {
            return null;
        }
        return OperationLogDocument.builder()
                .logId(log.getLogId())
                .operationType(log.getOperationType())
                .operationDate(log.getOperationDate())
                .userId(log.getUserId())
                .userRole(log.getUserRole())
                .affectedProductId(log.getAffectedProductId())
                .details(log.getDetails())
                .datosDetalle(log.getDetails())
                .build();
    }

    private OperationLog toDomain(OperationLogDocument document) {
        if (document == null) {
            return null;
        }
        var detailData = document.getDetails() != null ? document.getDetails() : document.getDatosDetalle();
        return OperationLog.builder()
                .logId(document.getLogId())
                .operationType(document.getOperationType())
                .operationDate(document.getOperationDate())
                .userId(document.getUserId())
                .userRole(document.getUserRole())
                .affectedProductId(document.getAffectedProductId())
                .details(detailData)
                .build();
    }
}