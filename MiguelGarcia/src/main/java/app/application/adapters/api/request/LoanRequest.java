package app.application.adapters.api.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class LoanRequest {

    @NotBlank(message = "El tipo de préstamo es obligatorio")
    @Pattern(regexp = "PERSONAL|BUSINESS|MORTGAGE|VEHICLE", message = "Tipo de préstamo inválido. Valores válidos: PERSONAL, BUSINESS, MORTGAGE, VEHICLE")
    private String loanType;

    @NotBlank(message = "La identificación del cliente es obligatoria")
    private String clientIdentification;

    @DecimalMin(value = "1.0", message = "El monto solicitado debe ser mayor que 0")
    private double requestedAmount;

    @Min(value = 1, message = "El plazo en meses debe ser al menos 1")
    @Max(value = 360, message = "El plazo en meses no puede superar 360")
    private int termMonths;

    // Keep both names for backward compatibility; disbursementAccountNumber is used by domain flow.
    private String destinationAccountNumber;

    private String disbursementAccountNumber;
}
