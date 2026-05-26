package app.application.adapters.api.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class NaturalClientResponse {

    private Long clientId;
    private String documentNumber;
    private String fullname;
    private String email;
    private String phoneNumber;
    private String address;
    private String userStatus;
    private LocalDate birthDate;

}