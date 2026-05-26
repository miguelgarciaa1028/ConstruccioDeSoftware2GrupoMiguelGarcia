package app.domain.services;

import app.domain.models.OperationLog;
import app.domain.models.User;
import app.domain.ports.out.OperationLogPort;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final OperationLogPort operationLogPort;

    public void logCreate(
            String operationType,
            String description,
            String entityType,
            String entityId,
            Map<String, Object> details,
            User user
    ) {

        Map<String, Object> data = new HashMap<>();

        if (details != null) {
            data.putAll(details);
        }

        data.put("description", description);

        OperationLog log = OperationLog.builder()
                .logId(UUID.randomUUID().toString())
                .operationType("CREATE:" + operationType)
                .operationDate(LocalDateTime.now())
                .userId(user != null ? user.getUserId() : 0)
                .userRole(user != null ? user.getRole() : "SYSTEM")
                .affectedProductId(entityType + ":" + entityId)
                .details(data)
                .build();

        operationLogPort.save(log);
    }

    public void logUpdate(
            String operationType,
            String description,
            String entityType,
            String entityId,
            Map<String, Object> oldData,
            Map<String, Object> newData,
            User user
    ) {

        Map<String, Object> details = new HashMap<>();

        if (oldData != null) {
            details.put("before", oldData);
        }

        if (newData != null) {
            details.put("after", newData);
        }

        details.put("description", description);

        OperationLog log = OperationLog.builder()
                .logId(UUID.randomUUID().toString())
                .operationType("UPDATE:" + operationType)
                .operationDate(LocalDateTime.now())
                .userId(user != null ? user.getUserId() : 0)
                .userRole(user != null ? user.getRole() : "SYSTEM")
                .affectedProductId(entityType + ":" + entityId)
                .details(details)
                .build();

        operationLogPort.save(log);
    }

    public void logDelete(
            String operationType,
            String description,
            String entityType,
            String entityId,
            User user
    ) {

        Map<String, Object> details = new HashMap<>();
        details.put("description", description);

        OperationLog log = OperationLog.builder()
                .logId(UUID.randomUUID().toString())
                .operationType("DELETE:" + operationType)
                .operationDate(LocalDateTime.now())
                .userId(user != null ? user.getUserId() : 0)
                .userRole(user != null ? user.getRole() : "SYSTEM")
                .affectedProductId(entityType + ":" + entityId)
                .details(details)
                .build();

        operationLogPort.save(log);
    }

    public void logAction(
            String operationType,
            String description,
            String entityType,
            String entityId,
            Map<String, Object> details,
            User user
    ) {

        Map<String, Object> data = new HashMap<>();

        if (details != null) {
            data.putAll(details);
        }

        data.put("description", description);

        OperationLog log = OperationLog.builder()
                .logId(UUID.randomUUID().toString())
                .operationType(operationType)
                .operationDate(LocalDateTime.now())
                .userId(user != null ? user.getUserId() : 0)
                .userRole(user != null ? user.getRole() : "SYSTEM")
                .affectedProductId(entityType + ":" + entityId)
                .details(data)
                .build();

        operationLogPort.save(log);
    }

    public List<OperationLog> findAllLogs() {
        return operationLogPort.findAll();
    }

    public List<OperationLog> findLogsByUserId(int userId) {
        return operationLogPort.findByUserId(userId);
    }

    public List<OperationLog> findLogsByAction(String action) {
        return operationLogPort.findByAction(action);
    }

    public List<OperationLog> findLogsByEntityId(String entityId) {
        return operationLogPort.findByEntityId(entityId);
    }

    public List<OperationLog> findLogsByAffectedProduct(String productId) {
        return operationLogPort.findByAffectedProductId(productId);
    }

    public List<OperationLog> findLogsByDateRange(
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        return operationLogPort.findByDateRange(startDate, endDate);
    }
}