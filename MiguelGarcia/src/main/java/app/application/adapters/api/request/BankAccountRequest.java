package app.application.adapters.api.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class BankAccountRequest {

    @NotBlank(message = "La identificación del propietario es obligatoria")
    private String ownerIdentification;

    @NotBlank(message = "El tipo de cuenta es obligatorio")
    @Pattern(regexp = "SAVINGS|CHECKING|PERSONAL|BUSINESS", message = "El tipo de cuenta debe ser SAVINGS, CHECKING, PERSONAL o BUSINESS")
    private String accountType;

    @NotBlank(message = "La moneda es obligatoria")
    @Pattern(regexp = "COP|USD|EUR", message = "La moneda debe ser COP, USD o EUR")
    private String currency;

    @DecimalMin(value = "0.0", message = "El saldo inicial no puede ser negativo")
    private BigDecimal initialBalance;

    private String productCode;
}
