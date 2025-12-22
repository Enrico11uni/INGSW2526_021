package it.unina.bugboard.exception;

public class ResourceNotFoundException extends BugBoardException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
