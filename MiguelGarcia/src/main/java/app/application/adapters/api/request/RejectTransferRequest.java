package app.application.adapters.api.request;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class RejectTransferRequest {

    @Min(value = 1, message = "El identificador de la transferencia debe ser mayor que 0")
    private int transferId;

}