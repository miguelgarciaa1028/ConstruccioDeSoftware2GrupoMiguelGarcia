package app.application.adapters.api.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateCompanyClientRequest {

    @Size(min = 2, max = 100, message = "El nombre o razón social debe tener entre 2 y 100 caracteres")
    private String fullname;

    @Email(message = "El correo electrónico no tiene un formato válido")
    private String email;

    @Size(min = 7, max = 15, message = "El número de teléfono debe tener entre 7 y 15 dígitos")
    private String phoneNumber;

    private String address;
    private String legalRepresentativeDocument;
}
