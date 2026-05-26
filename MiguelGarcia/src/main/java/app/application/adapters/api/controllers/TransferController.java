package app.application.adapters.api.controllers;

import app.application.adapters.api.request.ApproveTransferRequest;
import app.application.adapters.api.request.TransferRequest;
import app.application.adapters.api.request.RejectTransferRequest;
import jakarta.validation.Valid;
import app.application.adapters.api.response.ApiResponse;
import app.domain.models.Transfer;
import app.application.adapters.api.mappers.TransferMapper;
import app.domain.ports.in.TransferInPort;
import app.domain.services.BankAccountService;
import app.infrastructure.security.AuthenticatedUserResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/transfers", "/api/v1/transferencias"})
@RequiredArgsConstructor
public class TransferController {

    private final TransferInPort transferInPort;
    private final BankAccountService bankAccountService;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    @PostMapping
    @PreAuthorize("hasAnyRole('NATURAL_PERSON_CLIENT', 'COMPANY_CLIENT', 'BUSINESS_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<Void> createTransfer(@Valid @RequestBody TransferRequest request) {

        Transfer transfer = TransferMapper.toDomain(request);
        transferInPort.createTransfer(transfer, authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Transferencia creada correctamente")
                .build();
    }

    @PostMapping("/approve")
    @PreAuthorize("hasRole('COMPANY_SUPERVISOR')")
    public ApiResponse<Void> approveTransfer(@Valid @RequestBody ApproveTransferRequest request) {

        transferInPort.approveTransfer(TransferMapper.toApproveId(request), authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Transferencia aprobada correctamente")
                .build();
    }

    @PostMapping("/reject")
    @PreAuthorize("hasRole('COMPANY_SUPERVISOR')")
    public ApiResponse<Void> rejectTransfer(@Valid @RequestBody RejectTransferRequest request) {

        transferInPort.rejectTransfer(request.getTransferId(), authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Transferencia rechazada correctamente")
                .build();
    }

    @PostMapping("/expire")
    @PreAuthorize("hasRole('INTERNAL_ANALYST')")
    public ApiResponse<Void> expireTransfers() {

        transferInPort.expirePendingTransfers(authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Transferencias expiradas procesadas")
                .build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<Transfer>> findAllTransfers() {
        var currentUser = authenticatedUserResolver.resolveCurrentUser();
        List<Transfer> transfers = transferInPort.findAllTransfers();
        if (!"INTERNAL_ANALYST".equals(currentUser.getRole()) && !"BACK_OFFICE".equals(currentUser.getRole())) {
            transfers = transfers.stream()
                    .filter(transfer -> {
                        if (transfer.getSourceAccountNumber() == null) return false;
                        try {
                            var account = bankAccountService.findAccountByNumber(transfer.getSourceAccountNumber());
                            return currentUser.getRelatedClientId() != null && currentUser.getRelatedClientId().equals(account.getOwnerIdentification());
                        } catch (Exception e) {
                            return false;
                        }
                    })
                    .toList();
        }

        return ApiResponse.<List<Transfer>>builder()
                .success(true)
                .message("Transferencias encontradas")
                .data(transfers)
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Transfer> findTransferById(@PathVariable long id) {
        var currentUser = authenticatedUserResolver.resolveCurrentUser();
        Transfer transfer = transferInPort.findTransferById(id);
        if (transfer == null) {
            throw new IllegalArgumentException("Transferencia no encontrada");
        }
        if (!"INTERNAL_ANALYST".equals(currentUser.getRole()) && !"BACK_OFFICE".equals(currentUser.getRole())) {
            if (transfer.getSourceAccountNumber() == null) {
                throw new AccessDeniedException("No tiene permisos para ver esta transferencia");
            }
            var account = bankAccountService.findAccountByNumber(transfer.getSourceAccountNumber());
            if (currentUser.getRelatedClientId() == null || !currentUser.getRelatedClientId().equals(account.getOwnerIdentification())) {
                throw new AccessDeniedException("No tiene permisos para ver esta transferencia");
            }
        }
        return ApiResponse.<Transfer>builder()
                .success(true)
                .message("Transferencia encontrada")
                .data(transfer)
                .build();
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('COMPANY_SUPERVISOR')")
    public ApiResponse<List<Transfer>> findPendingTransfers() {
        return ApiResponse.<List<Transfer>>builder()
                .success(true)
                .message("Transferencias pendientes encontradas")
                .data(transferInPort.findPendingTransfers())
                .build();
    }
}