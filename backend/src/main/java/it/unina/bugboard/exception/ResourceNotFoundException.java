package it.unina.bugboard.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND) // 404
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resourceName, String fieldName, Object valoreField) {
        // Messaggio di errore standard
        super(resourceName+" con "+fieldName+": "+valoreField+" non trovato");
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
