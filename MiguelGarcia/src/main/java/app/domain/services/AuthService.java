package app.domain.services;

import app.domain.models.User;
import app.domain.ports.in.AuthInPort;
import app.domain.ports.out.UserPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements AuthInPort {

    private final UserPort userPort;

    @Override
    public User login(String username, String password) {

        User user = userPort.findByUsername(username);

        if (user == null) {
            throw new IllegalArgumentException("Credenciales invalidas");
        }

        if (!password.equals(user.getPassword())) {
            throw new IllegalArgumentException("Credenciales invalidas");
        }

        if (!"ACTIVE".equals(user.getUserStatus())) {
            throw new IllegalArgumentException("El usuario no esta activo");
        }

        return user;
    }
}