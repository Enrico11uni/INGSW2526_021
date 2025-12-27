package it.unina.bugboard.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.unina.bugboard.config.AppConfig;
import it.unina.bugboard.exception.BugBoardException;
import it.unina.bugboard.model.Utente;
import it.unina.bugboard.util.ApiErrorHandler;
import it.unina.bugboard.util.UtenteSession;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class UtenteService {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String BASE_URI = AppConfig.API_BASE_URL + "/utenti";

    public void cambiaPassword(Long userId, String vecchiaPassword, String nuovaPassword) throws IOException, InterruptedException, BugBoardException {
        // 1. Costruiamo il payload JSON (Map<String, String>)
        Map<String, String> payload = new HashMap<>();
        payload.put("vecchiaPassword", vecchiaPassword);
        payload.put("nuovaPassword", nuovaPassword);

        String jsonBody = mapper.writeValueAsString(payload);

        // 2. Costruiamo la richiesta PATCH
        HttpRequest request = getAuthRequest(BASE_URI + "/" + userId + "/password")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonBody))
                .header("Content-Type", "application/json")
                .build();

        // 3. Invio e gestione errore
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);
    }

    public void creaUtente(Utente utente) throws IOException, InterruptedException, BugBoardException {
        String jsonBody = mapper.writeValueAsString(utente);

        HttpRequest request = getAuthRequest(BASE_URI)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);
    }

    // Helper per l'autenticazione
    private HttpRequest.Builder getAuthRequest(String uri) {
        String token = UtenteSession.getInstance().getToken();
        return HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json");
    }
}