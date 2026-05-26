package app.domain.ports.in;

import app.domain.models.User;

public interface AuthInPort {
    User login(String username, String password);
}