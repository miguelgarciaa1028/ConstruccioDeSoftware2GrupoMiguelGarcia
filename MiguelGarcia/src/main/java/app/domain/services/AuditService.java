package app.domain.services;

import app.domain.models.OperationLog;
import app.domain.models.User;
import app.domain.ports.out.OperationLogPort;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;


@Service
public class AuditService {

    private final OperationLogPort operationLogPort;

    public AuditService(OperationLogPort operationLogPort) {
        this.operationLogPort = operationLogPort;
    }

    public void log(
            String operationType,
            String description,
            String entityType,
            String entityId,
            Map<String, Object> before,
            Map<String, Object> after,
            User user) {

        Map<String, Object> details = new HashMap<>();

        if (before != null) {
            details.put("before", before);
        }

        if (after != null) {
            details.put("after", after);
        }

        details.put("description", description);

        OperationLog log = OperationLog.builder()
                .logId(UUID.randomUUID().toString())
                .operationType(operationType)
                .operationDate(LocalDateTime.now())
                .userId(user != null ? user.getUserId() : null)
                .userRole(user != null ? user.getRole() : null)
                .affectedProductId(entityType + ":" + entityId)
                .details(details)
                .build();

        operationLogPort.save(log);
    }
}
