package it.unina.bugboard.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.unina.bugboard.config.AppConfig;
import it.unina.bugboard.exception.BugBoardException;
import it.unina.bugboard.exception.LoginException;
import it.unina.bugboard.model.Utente;
import it.unina.bugboard.util.ApiErrorHandler;
import it.unina.bugboard.util.UtenteSession;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

public class AuthService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public boolean login(String email, String password) throws IOException, InterruptedException, BugBoardException {

        String jsonBody = creaJsonLogin(email, password);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.API_BASE_URL + "/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);
        return elaboraSuccessoLogin(response);
    }

    public void logout() {
        UtenteSession.getInstance().pulisciSessione();
    }

    // Metodi helper privati
    private String creaJsonLogin(String email, String password) throws JsonProcessingException {
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", email);
        credentials.put("password", password);
        return mapper.writeValueAsString(credentials);
    }

    private boolean elaboraSuccessoLogin(HttpResponse<String> response) throws JsonProcessingException, LoginException {
        JsonNode rootNode = mapper.readTree(response.body());

        String token = estraiToken(rootNode);
        Utente utente = estraiUtente(rootNode);

        if (isValidLoginData(token, utente)) {
            UtenteSession.getInstance().impostaSessione(utente, token);
            return true;
        }

        throw new LoginException("Risposta del server incompleta: Token o Utente mancanti.");
    }

    private boolean isValidLoginData(String token, Utente utente) {
        return token != null && !token.isEmpty() && utente != null;
    }

    private String estraiToken(JsonNode node) {
        return node.has("token") ? node.get("token").asText() : null;
    }

    private Utente estraiUtente(JsonNode node) throws JsonProcessingException {
        return node.has("utente") ? mapper.treeToValue(node.get("utente"), Utente.class) : null;
    }
}