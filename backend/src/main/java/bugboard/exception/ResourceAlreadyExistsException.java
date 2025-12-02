package bugboard.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT) // 409
public class ResourceAlreadyExistsException extends RuntimeException {
    public ResourceAlreadyExistsException(String resourceName, String fieldName, Object uniqueValue)  {
        // Messaggio di errore standard
        super(resourceName + " con "+fieldName+": " + uniqueValue + " già esistente");
    }

    public ResourceAlreadyExistsException(String message) {
        super(message);
    }
}
