package app.application.adapters.api.controllers;

import app.application.adapters.api.request.BankAccountRequest;
import app.application.adapters.api.request.LoanRequest;
import jakarta.validation.Valid;
import app.application.adapters.api.response.ApiResponse;
import app.domain.models.BankAccount;
import app.application.adapters.api.mappers.BankAccountMapper;
import app.application.adapters.api.mappers.LoanMapper;
import app.domain.models.BankProduct;
import app.domain.models.Loan;
import app.domain.ports.in.BankProductInPort;
import app.domain.services.ProductService;
import app.infrastructure.security.AuthenticatedUserResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/products", "/api/v1/productos"})
@RequiredArgsConstructor
public class BankProductController {

    private final BankProductInPort bankProductInPort;
    private final app.domain.services.ProductService productService;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<BankProduct>> listProducts() {
        return ApiResponse.<List<BankProduct>>builder()
                .success(true)
                .message("Catálogo de productos bancarios")
                .data(productService.findAllProducts())
                .build();
    }

    @PostMapping("/accounts/natural")
    @PreAuthorize("hasRole('BANK_TELLER_EMPLOYEE')")
    public ApiResponse<Void> openNaturalAccount(@Valid @RequestBody BankAccountRequest request) {

        BankAccount account = BankAccountMapper.toDomain(request);
        bankProductInPort.openNaturalClientBankAccount(account, authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Cuenta creada correctamente")
                .build();
    }

    @PostMapping("/accounts/company")
    @PreAuthorize("hasRole('BANK_TELLER_EMPLOYEE')")
    public ApiResponse<Void> openCompanyAccount(@Valid @RequestBody BankAccountRequest request) {

        BankAccount account = BankAccountMapper.toDomain(request);
        bankProductInPort.openBusinessClientBankAccount(account, authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Cuenta creada correctamente")
                .build();
    }

    @PostMapping("/loans/natural")
    @PreAuthorize("hasAnyRole('NATURAL_PERSON_CLIENT', 'COMMERCIAL_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<Void> requestNaturalLoan(@Valid @RequestBody LoanRequest request) {

        Loan loan = LoanMapper.toDomain(request);
        if (loan.getDisbursementAccountNumber() == null || loan.getDisbursementAccountNumber().isBlank()) {
            loan.setDisbursementAccountNumber(request.getDestinationAccountNumber());
        }

        bankProductInPort.requestNaturalClientLoan(loan, authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Solicitud de préstamo creada correctamente")
                .build();
    }

    @PostMapping("/loans/company")
    @PreAuthorize("hasAnyRole('COMPANY_CLIENT', 'COMMERCIAL_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<Void> requestCompanyLoan(@Valid @RequestBody LoanRequest request) {

        Loan loan = LoanMapper.toDomain(request);
        if (loan.getDisbursementAccountNumber() == null || loan.getDisbursementAccountNumber().isBlank()) {
            loan.setDisbursementAccountNumber(request.getDestinationAccountNumber());
        }

        bankProductInPort.requestBusinessClientLoan(loan, authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Solicitud de préstamo creada correctamente")
                .build();
    }

    @PostMapping("/catalog")
    @PreAuthorize("hasRole('INTERNAL_ANALYST')")
    public ApiResponse<Void> createProduct(@RequestBody BankProduct product) {

        bankProductInPort.createBankingProduct(product, authenticatedUserResolver.resolveCurrentUser());

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Producto creado correctamente")
                .build();
    }
}