package app.domain.services;

import app.domain.enums.UserStatus;
import app.domain.exceptions.BusinessException;
import app.domain.models.Client;

public final class ValidateClientBlockedPolicy {

    private ValidateClientBlockedPolicy() {
    }

    public static void validateNotBlocked(Client client) {

        if (client == null) {
            throw new BusinessException("El cliente es obligatorio");
        }

        if (client.getUserStatus() == UserStatus.SUSPENDED) {
            throw new BusinessException(
                    "Un cliente bloqueado no puede realizar esta operación"
            );
        }

        if (client.getUserStatus() == UserStatus.INACTIVE) {
            throw new BusinessException(
                    "Un cliente inactivo no puede realizar esta operación"
            );
        }
    }
}