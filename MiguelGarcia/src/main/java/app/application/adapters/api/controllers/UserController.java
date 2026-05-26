package app.application.adapters.api.controllers;

import app.application.adapters.api.request.LoginRequest;
import app.application.adapters.api.request.UserRequest;
import jakarta.validation.Valid;
import app.application.adapters.api.response.ApiResponse;
import app.domain.models.User;
import app.domain.services.UserService;
import app.infrastructure.security.AuthenticatedUserResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping({"/api/v1/usuarios", "/api/v1/users"})
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    @PostMapping
    @PreAuthorize("hasAnyRole('INTERNAL_ANALYST', 'BACK_OFFICE')")
    public ResponseEntity<ApiResponse<User>> create(@Valid @RequestBody UserRequest req) {
        User user = new User();
        user.setRelatedClientId(req.getRelatedClientDocumentNumber());
        user.setFullName(req.getFullName());
        user.setDocumentNumber(req.getDocumentNumber());
        user.setEmail(req.getEmail());
        user.setPhoneNumber(req.getPhoneNumber());
        user.setAddress(req.getAddress());
        user.setRole(req.getRole());
        user.setPassword(req.getPassword());
        user.setBirthDate(req.getBirthDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<User>builder()
                        .success(true)
                        .message("Usuario creado exitosamente")
                        .data(userService.createUser(user, authenticatedUserResolver.resolveCurrentUser()))
                        .build());
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<User>> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(ApiResponse.<User>builder()
                .success(true)
                .message("Login exitoso")
                .data(userService.login(req.getUsername(), req.getPassword()))
                .build());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('INTERNAL_ANALYST', 'BACK_OFFICE')")
    public ResponseEntity<ApiResponse<List<User>>> findAll() {
        return ResponseEntity.ok(ApiResponse.<List<User>>builder()
                .success(true)
                .message("Usuarios obtenidos")
                .data(userService.findAll())
                .build());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('INTERNAL_ANALYST', 'BACK_OFFICE')")
    public ResponseEntity<ApiResponse<User>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<User>builder()
                .success(true)
                .message("Usuario encontrado")
                .data(userService.findById(id))
                .build());
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('INTERNAL_ANALYST', 'BACK_OFFICE')")
    public ResponseEntity<ApiResponse<User>> updateStatus(
            @PathVariable Long id, @RequestParam String estado) {
        return ResponseEntity.ok(ApiResponse.<User>builder()
                .success(true)
                .message("Estado actualizado")
                .data(userService.updateStatus(id, estado))
                .build());
    }
}