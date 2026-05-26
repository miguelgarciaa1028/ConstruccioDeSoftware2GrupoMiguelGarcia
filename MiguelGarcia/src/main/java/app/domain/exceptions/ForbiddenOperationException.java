package app.domain.exceptions;


public class ForbiddenOperationException extends BusinessException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}


