package app.application.adapters.api.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CompanyClientRequest {


    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 6, max = 20, message = "El número de documento debe tener entre 6 y 20 caracteres")
    private String documentNumber;

    @NotBlank(message = "El nombre o razón social es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre o razón social debe tener entre 2 y 100 caracteres")
    private String fullname;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico no tiene un formato válido")
    private String email;

    @NotBlank(message = "El número de teléfono es obligatorio")
    @Size(min = 7, max = 15, message = "El número de teléfono debe tener entre 7 y 15 dígitos")
    private String phoneNumber;

    @NotBlank(message = "La dirección es obligatoria")
    private String address;

    private String legalRepresentativeDocument;
}
