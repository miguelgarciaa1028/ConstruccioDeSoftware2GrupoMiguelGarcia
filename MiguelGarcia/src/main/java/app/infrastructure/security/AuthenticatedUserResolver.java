package app.infrastructure.security;

import app.domain.models.User;
import app.domain.ports.out.UserPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthenticatedUserResolver {

    private final UserPort userPort;

    public User resolveCurrentUser() {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null || username.isBlank()) {
            throw new IllegalStateException("No hay un usuario autenticado disponible");
        }

        User user = userPort.findByUsername(username);
        if (user == null) {
            throw new IllegalStateException("No se encontró el usuario autenticado: " + username);
        }

        return user;
    }
}

