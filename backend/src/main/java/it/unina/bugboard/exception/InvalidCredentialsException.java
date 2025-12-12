package it.unina.bugboard.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)  // 401
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        // Messaggio di errore standard
        super("Email o password non validi. Riprova");
    }

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
