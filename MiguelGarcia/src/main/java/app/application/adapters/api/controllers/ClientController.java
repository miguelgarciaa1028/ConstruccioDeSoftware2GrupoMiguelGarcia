package app.application.adapters.api.controllers;

import app.application.adapters.api.request.CompanyClientRequest;
import app.application.adapters.api.request.NaturalClientRequest;
import app.application.adapters.api.request.UpdateCompanyClientRequest;
import app.application.adapters.api.request.UpdateNaturalClientRequest;
import app.application.adapters.api.response.ApiResponse;
import app.domain.models.CompanyClient;
import app.domain.models.NaturalClient;
import app.domain.ports.in.ClientManagementInPort;
import jakarta.validation.Valid;
import app.infrastructure.security.AuthenticatedUserResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/clients", "/api/v1/clientes"})
@RequiredArgsConstructor
public class ClientController {

    private final ClientManagementInPort clientManagementInPort;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    @PostMapping("/natural")
    @PreAuthorize("hasAnyRole('COMMERCIAL_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<Void> createNaturalClient(@Valid @RequestBody NaturalClientRequest request) {
        NaturalClient client = NaturalClient.builder()
                .documentNumber(request.getDocumentNumber())
                .fullname(request.getFullname())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .address(request.getAddress())
                .birthDate(request.getBirthDate())
                .build();
        clientManagementInPort.createNaturalClient(client);
        return ApiResponse.<Void>builder().success(true).message("Cliente natural creado correctamente").build();
    }

    @PutMapping("/natural/{documentNumber}")
    @PreAuthorize("hasAnyRole('COMMERCIAL_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<Void> updateNaturalClient(@PathVariable String documentNumber, @Valid @RequestBody UpdateNaturalClientRequest request) {
        NaturalClient client = NaturalClient.builder()
                .fullname(request.getFullname())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .address(request.getAddress())
                .build();
        clientManagementInPort.updateNaturalClient(documentNumber, client, authenticatedUserResolver.resolveCurrentUser());
        return ApiResponse.<Void>builder().success(true).message("Cliente natural actualizado correctamente").build();
    }

    @PostMapping("/company")
    @PreAuthorize("hasAnyRole('COMMERCIAL_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<Void> createCompanyClient(@Valid @RequestBody CompanyClientRequest request) {
        CompanyClient client = CompanyClient.builder()
                .documentNumber(request.getDocumentNumber())
                .fullname(request.getFullname())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .address(request.getAddress())
                .build();
        clientManagementInPort.createBusinessClient(client);
        return ApiResponse.<Void>builder().success(true).message("Cliente empresa creado correctamente").build();
    }

    @PutMapping("/company/{documentNumber}")
    @PreAuthorize("hasAnyRole('COMMERCIAL_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<Void> updateCompanyClient(@PathVariable String documentNumber, @Valid @RequestBody UpdateCompanyClientRequest request) {
        CompanyClient client = CompanyClient.builder()
                .documentNumber(documentNumber)
                .fullname(request.getFullname())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .address(request.getAddress())
                .build();
        clientManagementInPort.updateBusinessClient(documentNumber, client, authenticatedUserResolver.resolveCurrentUser());
        return ApiResponse.<Void>builder().success(true).message("Cliente empresa actualizado correctamente").build();
    }

    @GetMapping("/natural")
    @PreAuthorize("hasAnyRole('COMMERCIAL_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<List<NaturalClient>> findAllNaturalClients() {
        return ApiResponse.<List<NaturalClient>>builder()
                .success(true)
                .message("Clientes naturales encontrados")
                .data(clientManagementInPort.findAllNaturalClients())
                .build();
    }

    @GetMapping("/natural/{id}")
    @PreAuthorize("hasAnyRole('COMMERCIAL_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<NaturalClient> findNaturalClientById(@PathVariable String id) {
        return ApiResponse.<NaturalClient>builder()
                .success(true)
                .message("Cliente natural encontrado")
                .data(clientManagementInPort.findNaturalClientByDocument(id))
                .build();
    }

    @GetMapping("/company")
    @PreAuthorize("hasAnyRole('COMMERCIAL_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<List<CompanyClient>> findAllCompanyClients() {
        return ApiResponse.<List<CompanyClient>>builder()
                .success(true)
                .message("Clientes empresa encontrados")
                .data(clientManagementInPort.findAllCompanyClients())
                .build();
    }

    @GetMapping("/company/{id}")
    @PreAuthorize("hasAnyRole('COMMERCIAL_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<CompanyClient> findCompanyClientById(@PathVariable String id) {
        return ApiResponse.<CompanyClient>builder()
                .success(true)
                .message("Cliente empresa encontrado")
                .data(clientManagementInPort.findCompanyClientByDocument(id))
                .build();
    }
}
