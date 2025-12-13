package it.unina.bugboard.exception;

import it.unina.bugboard.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // InvalidCredentialsException: Errore 401
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentialsException(InvalidCredentialsException ex){
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    // PermissionDeniedException: Errore 403
    @ExceptionHandler(PermissionDeniedException.class)
    public ResponseEntity<ErrorResponse> handlePermissionDeniedException(PermissionDeniedException ex){
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    // ResourceNotFoundException: Errore 404
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex){
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // ResourceAlreadyExistsException: Errore 409
    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleResourceAlreadyExistsException(ResourceAlreadyExistsException ex){
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    // InvalidStateTransitionException: Errore 400
    @ExceptionHandler(InvalidStateTransitionException.class)
    public ResponseEntity<ErrorResponse> handleInvalidStateTransitionException(InvalidStateTransitionException ex){
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // StorageException: Errore 500
    @ExceptionHandler(StorageException.class)
    public ResponseEntity<ErrorResponse> handleStorageException(StorageException ex){
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    // Metodo privato Helper
    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message){
        ErrorResponse response = new ErrorResponse(status.value(), message);
        return new ResponseEntity<>(response, status);
    }
}
