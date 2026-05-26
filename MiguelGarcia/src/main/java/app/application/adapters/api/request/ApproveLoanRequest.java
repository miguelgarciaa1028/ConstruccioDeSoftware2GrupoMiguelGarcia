package app.application.adapters.api.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ApproveLoanRequest {

    @Min(value = 1, message = "El identificador del préstamo debe ser mayor que 0")
    private int loanId;

    @DecimalMin(value = "1.0", message = "El monto aprobado debe ser mayor que 0")
    private double approvedAmount;

    @DecimalMin(value = "0.1", message = "La tasa de interés debe ser mayor que 0")
    @DecimalMax(value = "100.0", message = "La tasa de interés no puede superar 100")
    private double interestRate;
}
