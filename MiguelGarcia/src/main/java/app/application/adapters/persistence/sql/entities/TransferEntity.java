package app.application.adapters.persistence.sql.entities;

import app.domain.enums.TransferStatus;
import app.domain.models.Transfer;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferEntity {

    @Id
    private Long  transferId;

    private String sourceAccountNumber;

    private String destinationAccountNumber;

    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    private LocalDateTime creationDate;

    private LocalDateTime approvalDate;

    private Long approvedByUserId;

    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    @Column(length = 1000)
    private String description;

    public static TransferEntity fromDomain(Transfer transfer) {
        if (transfer == null) {
            return null;
        }

        return TransferEntity.builder()
                .transferId(transfer.getTransferId())
                .sourceAccountNumber(transfer.getSourceAccountNumber())
                .destinationAccountNumber(transfer.getDestinationAccountNumber())
                .amount(transfer.getAmount())
                .creationDate(transfer.getCreationDate())
                .approvalDate(transfer.getApprovalDate())
                .approvedByUserId(transfer.getApprovedByUserId())
                .status(transfer.getStatus())
                .description(transfer.getDescription())
                .build();
    }

    public Transfer toDomain() {
        return Transfer.builder()
                .transferId(transferId)
                .sourceAccountNumber(sourceAccountNumber)
                .destinationAccountNumber(destinationAccountNumber)
                .amount(amount)
                .creationDate(creationDate)
                .approvalDate(approvalDate)
                .approvedByUserId(approvedByUserId)
                .status(status)
                .description(description)
                .build();
    }
}