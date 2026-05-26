package app.application.adapters.persistence.mongodb.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "operation_logs")
public class OperationLogDocument {

    @Id
    private String logId;

    private String operationType;

    private LocalDateTime operationDate;

    private int userId;

    private String userRole;

    private String affectedProductId;

    private Map<String, Object> details;

    // Alias expected by business schema for variable detail payload.
    private Map<String, Object> datosDetalle;
}