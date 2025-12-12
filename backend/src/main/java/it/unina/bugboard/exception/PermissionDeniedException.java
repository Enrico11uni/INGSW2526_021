package it.unina.bugboard.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN) // 403
public class PermissionDeniedException extends RuntimeException {
    public PermissionDeniedException()  {
        // Messaggio di errore standard
        super("Permesso negato. Non hai i diritti necessari per eseguire questa operazione");
    }

    public PermissionDeniedException(String message) {
        super(message);
    }
}
