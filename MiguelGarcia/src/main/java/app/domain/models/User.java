package app.domain.models;

import lombok.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    // Campos necesarios para el sistema
    private int userId;
    private String relatedClientId;
    private String fullName;
    private String email;
    private String address;
    private String role;
    private String userStatus;
    private LocalDate birthDate;

    private Long id;
    private String username;
    private String password;
    private String documentNumber; 
    private String phoneNumber;
}