package app.application.adapters.api.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class OperationLogResponse {

    private String logId;
    private String operationType;
    private LocalDateTime operationDate;
    private int userId;
    private String userRole;
    private String affectedProductId;
    private Map<String, Object> details;

}