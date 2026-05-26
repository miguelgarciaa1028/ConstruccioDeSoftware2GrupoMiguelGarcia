package app.application.adapters.api.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class TransferRequest {

    @NotBlank(message = "El número de cuenta origen es obligatorio")
    private String sourceAccountNumber;

    @NotBlank(message = "El número de cuenta destino es obligatorio")
    private String destinationAccountNumber;

    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor que 0")
    private Double amount;

    private String description;
}
