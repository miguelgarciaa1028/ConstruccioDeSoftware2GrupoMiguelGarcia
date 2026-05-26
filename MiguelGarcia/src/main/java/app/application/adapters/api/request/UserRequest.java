package app.application.adapters.api.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.AssertTrue;
import lombok.Data;

@Data
public class UserRequest {

    @NotBlank(message = "username es requerido")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria y no puede estar vacía")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    private String password;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 6, max = 20, message = "El número de documento debe tener entre 6 y 20 caracteres")
    private String documentNumber;

    @NotBlank(message = "El nombre completo es obligatorio")
    private String fullName;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico no tiene un formato válido")
    private String email;

    @NotBlank(message = "El número de teléfono es obligatorio")
    @Size(min = 7, max = 15, message = "El número de teléfono debe tener entre 7 y 15 dígitos")
    private String phoneNumber;

    @NotBlank(message = "El rol es obligatorio")
    @Pattern(
        regexp = "NATURAL_PERSON_CLIENT|COMPANY_CLIENT|BANK_TELLER_EMPLOYEE|COMMERCIAL_EMPLOYEE|BUSINESS_EMPLOYEE|COMPANY_SUPERVISOR|INTERNAL_ANALYST|BACK_OFFICE",
        message = "Rol inválido. Valores válidos: NATURAL_PERSON_CLIENT, COMPANY_CLIENT, BANK_TELLER_EMPLOYEE, COMMERCIAL_EMPLOYEE, BUSINESS_EMPLOYEE, COMPANY_SUPERVISOR, INTERNAL_ANALYST, BACK_OFFICE"
    )
    private String role;

    private String relatedClientDocumentNumber;
    private String address;

    @Past(message = "La fecha de nacimiento debe ser una fecha anterior a la actual")
    private LocalDate birthDate;

    // Custom validator: users must be at least 18 years old if birthDate is provided
    @AssertTrue(message = "El usuario debe ser mayor de 18 años")
    private boolean isValidAge() {
        if (birthDate == null) return true;
        return LocalDate.now().minusYears(18).isAfter(birthDate) || LocalDate.now().minusYears(18).isEqual(birthDate);
    }
}
