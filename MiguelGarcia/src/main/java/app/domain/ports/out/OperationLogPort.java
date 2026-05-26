package app.domain.ports.out;
import app.domain.models.OperationLog;

import java.time.LocalDateTime;
import java.util.List;

public interface OperationLogPort {
    void save(OperationLog operationLog);
    List<OperationLog> findAll();
    List<OperationLog> findByUserName(String userName);
    List<OperationLog> findByEntityId(String entityId);
    List<OperationLog> findByAction(String action);
    List<OperationLog> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    List<OperationLog> findByUserId(int userId);
    List<OperationLog> findByAffectedProductId(String productId);
}
 
