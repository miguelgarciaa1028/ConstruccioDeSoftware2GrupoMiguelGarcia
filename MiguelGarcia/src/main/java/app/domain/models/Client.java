package app.domain.models;

import app.domain.enums.Role;
import app.domain.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class Client {
    private Long clientId;
    private String documentNumber;
    private String email;
    private String phoneNumber;
    private String address;
    private String status;
    private Role role;
    private UserStatus userStatus;
    private String fullname;
}