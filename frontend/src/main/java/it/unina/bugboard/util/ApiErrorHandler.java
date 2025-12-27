package it.unina.bugboard.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.unina.bugboard.exception.*;

import java.net.http.HttpResponse;

public class ApiErrorHandler {

    private static final ObjectMapper mapper = new ObjectMapper();

    private ApiErrorHandler() {}

    public static void handleResponse(HttpResponse<String> response) throws BugBoardException {
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return;
        }

        String errorMessage = "Errore sconosciuto";
        try {
            JsonNode rootNode = mapper.readTree(response.body());
            if (rootNode.has("message")) {
                errorMessage = rootNode.get("message").asText();
            } else if (rootNode.has("error")) {
                errorMessage = rootNode.get("error").asText();
            }
        } catch (Exception ignored) {
            errorMessage = "Errore HTTP " + response.statusCode();
        }

        switch (response.statusCode()) {
            case 400:
                throw new BugBoardException(errorMessage);
            case 401:
                throw new LoginException(errorMessage);
            case 403:
                throw new PermissionDeniedException(errorMessage);
            case 404:
                throw new ResourceNotFoundException(errorMessage);
            case 409:
                throw new DuplicateResourceException(errorMessage);
            case 500:
                throw new ServerException("Errore interno del server: " + errorMessage);
            default:
                throw new BugBoardException(errorMessage);
        }
    }
}