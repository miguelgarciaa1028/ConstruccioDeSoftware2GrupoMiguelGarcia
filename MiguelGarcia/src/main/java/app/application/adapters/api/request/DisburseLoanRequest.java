package app.application.adapters.api.request;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class DisburseLoanRequest {

    @Min(value = 1, message = "El identificador del préstamo debe ser mayor que 0")
    private int loanId;

}