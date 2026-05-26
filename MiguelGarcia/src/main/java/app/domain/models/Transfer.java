package app.domain.models;

import app.domain.enums.TransferStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transfer {

    private Long transferId;
    private String sourceAccountNumber;
    private String destinationAccountNumber;
    private BigDecimal amount;

    private LocalDateTime creationDate;
    private LocalDateTime approvalDate;

    private Long approvedByUserId;

    private TransferStatus status;
    private String description;
}