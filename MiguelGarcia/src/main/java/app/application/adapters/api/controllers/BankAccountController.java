package app.application.adapters.api.controllers;

import app.application.adapters.api.response.ApiResponse;
import app.domain.models.BankAccount;
import app.domain.services.BankAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/accounts", "/api/v1/cuentas"})
@RequiredArgsConstructor
public class BankAccountController {

    private final BankAccountService bankAccountService;

    @GetMapping("/{accountNumber}")
    @PreAuthorize("hasAnyRole('BANK_TELLER_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<BankAccount> findByAccountNumber(@PathVariable String accountNumber) {
        return ApiResponse.<BankAccount>builder()
                .success(true)
                .message("Cuenta encontrada")
                .data(bankAccountService.findAccountByNumber(accountNumber))
                .build();
    }

    @GetMapping("/owner/{identification}")
    @PreAuthorize("hasAnyRole('BANK_TELLER_EMPLOYEE', 'INTERNAL_ANALYST')")
    public ApiResponse<List<BankAccount>> findByOwner(@PathVariable String identification) {
        return ApiResponse.<List<BankAccount>>builder()
                .success(true)
                .message("Cuentas encontradas")
                .data(bankAccountService.findAccountsByOwnerIdentification(identification))
                .build();
    }
}

