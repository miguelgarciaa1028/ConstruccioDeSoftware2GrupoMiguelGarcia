package app.domain.services;

import app.domain.exceptions.BusinessException;

public final class ValidateAmountPolicy {

    private ValidateAmountPolicy() {
    }

    public static void validatePositiveAmount(double amount, String fieldName) {

        if (amount <= 0) {
            throw new BusinessException(
                    "El monto de " + fieldName + " debe ser mayor que cero"
            );
        }
    }
}