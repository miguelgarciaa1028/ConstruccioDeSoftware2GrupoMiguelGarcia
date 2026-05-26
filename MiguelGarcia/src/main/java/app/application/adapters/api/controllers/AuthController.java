package app.application.adapters.api.controllers;

import app.application.adapters.api.request.LoginRequest;
import jakarta.validation.Valid;
import app.application.adapters.api.response.ApiResponse;
import app.application.adapters.api.response.LoginResponse;
import app.infrastructure.security.JwtService;
import app.domain.models.User;
import app.domain.ports.in.AuthInPort;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/auth", "/api/v1/auth"})
@RequiredArgsConstructor
public class AuthController {

    private final AuthInPort authInPort;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {

        User user = authInPort.login(request.getUsername(), request.getPassword());
        String token = jwtService.generateToken(user.getUsername(), user.getRole());

        return ApiResponse.<LoginResponse>builder()
                .success(true)
                .message("Inicio de sesión exitoso")
                .data(LoginResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .role(user.getRole())
                        .status(user.getUserStatus())
                        .token(token)
                        .build())
                .build();
    }
}