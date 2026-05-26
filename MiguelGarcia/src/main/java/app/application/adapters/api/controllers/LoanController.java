package app.application.adapters.api.controllers;

import app.application.adapters.api.request.ApproveLoanRequest;
import app.application.adapters.api.request.DisburseLoanRequest;
import app.application.adapters.api.request.RejectLoanRequest;
import jakarta.validation.Valid;
import app.application.adapters.api.response.ApiResponse;
import app.domain.enums.LoanStatus;
import app.domain.models.Loan;
import app.application.adapters.api.mappers.LoanMapper;
import app.domain.ports.in.LoanApprovalInPort;
import app.infrastructure.security.AuthenticatedUserResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.security.access.AccessDeniedException;

@RestController
@RequestMapping({"/api/loans", "/api/v1/prestamos"})
@RequiredArgsConstructor
public class LoanController {

    private final LoanApprovalInPort loanApprovalInPort;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    @PostMapping("/approve")
    @PreAuthorize("hasRole('INTERNAL_ANALYST')")
    public ApiResponse<Void> approveLoan(@Valid @RequestBody ApproveLoanRequest request) {

        Loan loan = LoanMapper.toDomain(request);
        loanApprovalInPort.approveLoan(loan, authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Préstamo aprobado correctamente")
                .build();
    }

    @PostMapping("/reject")
    @PreAuthorize("hasRole('INTERNAL_ANALYST')")
    public ApiResponse<Void> rejectLoan(@Valid @RequestBody RejectLoanRequest request) {

        Loan loan = LoanMapper.toDomain(request);
        loanApprovalInPort.rejectLoan(loan, authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Préstamo rechazado correctamente")
                .build();
    }

    @PostMapping("/disburse")
    @PreAuthorize("hasAnyRole('INTERNAL_ANALYST', 'BACK_OFFICE')")
    public ApiResponse<Void> disburseLoan(@Valid @RequestBody DisburseLoanRequest request) {

        Loan loan = LoanMapper.toDomain(request);
        loanApprovalInPort.disburseLoan(loan, authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Préstamo desembolsado correctamente")
                .build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<Loan>> findAll() {
        var currentUser = authenticatedUserResolver.resolveCurrentUser();
        List<Loan> loans;
        if ("INTERNAL_ANALYST".equals(currentUser.getRole()) || "BACK_OFFICE".equals(currentUser.getRole())) {
            loans = loanApprovalInPort.findAllLoans();
        } else if ("NATURAL_PERSON_CLIENT".equals(currentUser.getRole()) || "COMPANY_CLIENT".equals(currentUser.getRole())) {
            loans = loanApprovalInPort.findAllLoans().stream()
                    .filter(loan -> currentUser.getRelatedClientId() != null && currentUser.getRelatedClientId().equals(loan.getClientIdentification()))
                    .toList();
        } else {
            throw new AccessDeniedException("No tiene permisos para listar préstamos");
        }

        return ApiResponse.<List<Loan>>builder()
                .success(true)
                .message("Préstamos encontrados")
                .data(loans)
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Loan> findById(@PathVariable long id) {
        var currentUser = authenticatedUserResolver.resolveCurrentUser();
        Loan loan = loanApprovalInPort.findLoanById(id);
        if (loan == null) {
            throw new IllegalArgumentException("Préstamo no encontrado");
        }
        if ("INTERNAL_ANALYST".equals(currentUser.getRole()) || "BACK_OFFICE".equals(currentUser.getRole())) {
            // full access
        } else if ("NATURAL_PERSON_CLIENT".equals(currentUser.getRole()) || "COMPANY_CLIENT".equals(currentUser.getRole())) {
            if (currentUser.getRelatedClientId() == null || !currentUser.getRelatedClientId().equals(loan.getClientIdentification())) {
                throw new AccessDeniedException("No tiene permisos para ver este préstamo");
            }
        } else {
            throw new AccessDeniedException("No tiene permisos para ver este préstamo");
        }
        return ApiResponse.<Loan>builder()
                .success(true)
                .message("Préstamo encontrado")
                .data(loan)
                .build();
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('INTERNAL_ANALYST')")
    public ApiResponse<List<Loan>> findByStatus(@PathVariable String status) {
        LoanStatus parsed;
        try {
            parsed = LoanStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Estado de préstamo inválido");
        }

        return ApiResponse.<List<Loan>>builder()
                .success(true)
                .message("Préstamos encontrados")
                .data(loanApprovalInPort.findLoansByStatus(parsed))
                .build();
    }
}