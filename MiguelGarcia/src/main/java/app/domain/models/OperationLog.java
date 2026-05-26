package app.domain.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperationLog {
    private String logId;
    private String operationType;
    private LocalDateTime operationDate;
    private int userId;
    private String userRole;
    private String affectedProductId;
    private Map<String, Object> details;
}

