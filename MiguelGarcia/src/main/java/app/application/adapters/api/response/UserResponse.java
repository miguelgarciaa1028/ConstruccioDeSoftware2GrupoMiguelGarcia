package app.application.adapters.api.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {

    private Long id;
    private int userId;
    private String username;
    private String documentNumber;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String role;
    private String userStatus;

}