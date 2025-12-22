package it.unina.bugboard.exception;

public class PermissionDeniedException extends BugBoardException {
    public PermissionDeniedException(String message) {
        super(message);
    }
}
