package app.application.adapters.api.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class NaturalClientRequest {

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 6, max = 20, message = "El número de documento debe tener entre 6 y 20 caracteres")
    private String documentNumber;

    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre completo debe tener entre 2 y 100 caracteres")
    private String fullname;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico no tiene un formato válido")
    private String email;

    @NotBlank(message = "El número de teléfono es obligatorio")
    @Size(min = 7, max = 15, message = "El número de teléfono debe tener entre 7 y 15 dígitos")
    private String phoneNumber;

    @NotBlank(message = "La dirección es obligatoria")
    private String address;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser una fecha anterior a la actual")
    private LocalDate birthDate;

    // Custom validator called during deserialization will check age >= 18
    @AssertTrue(message = "El cliente debe ser mayor de 18 años")
    private boolean isValidAge() {
        if (birthDate == null) return true;
        return LocalDate.now().minusYears(18).isAfter(birthDate) || LocalDate.now().minusYears(18).isEqual(birthDate);
    }
}
