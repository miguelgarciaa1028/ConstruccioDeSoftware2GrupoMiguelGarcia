package app.application.adapters.api.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CompanyClientResponse {

    private Long clientId;
    private String documentNumber;
    private String fullname;
    private String email;
    private String phoneNumber;
    private String address;
    private String userStatus;
    private String legalRepresentativeDocument;

}