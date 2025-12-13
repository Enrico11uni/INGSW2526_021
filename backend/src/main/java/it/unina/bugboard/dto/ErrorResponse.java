package it.unina.bugboard.dto;

import java.time.LocalDateTime;

public class ErrorResponse {

    private final LocalDateTime timestamp;
    private int statusCode;
    private String message;

    public ErrorResponse(int status,String message){
        this.timestamp = LocalDateTime.now();
        this.statusCode = status;
        this.message = message;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public int getStatusCode() { return statusCode; }
    public String getMessage() { return message; }


}
