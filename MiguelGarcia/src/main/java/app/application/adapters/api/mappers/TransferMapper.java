package app.application.adapters.api.mappers;

import app.application.adapters.api.request.TransferRequest;
import app.application.adapters.api.request.ApproveTransferRequest;
import app.domain.models.Transfer;

import java.math.BigDecimal;

public final class TransferMapper {

    private TransferMapper() {}

    public static Transfer toDomain(TransferRequest req) {
        if (req == null) return null;
        return Transfer.builder()
                .sourceAccountNumber(req.getSourceAccountNumber())
                .destinationAccountNumber(req.getDestinationAccountNumber())
                .amount(req.getAmount() == null ? null : BigDecimal.valueOf(req.getAmount()))
                .description(req.getDescription())
                .build();
    }

    public static int toApproveId(ApproveTransferRequest req) {
        return req.getTransferId();
    }
}

