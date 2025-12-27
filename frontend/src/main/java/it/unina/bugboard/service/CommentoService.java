package it.unina.bugboard.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.unina.bugboard.config.AppConfig;
import it.unina.bugboard.exception.BugBoardException;
import it.unina.bugboard.model.Commento;
import it.unina.bugboard.util.ApiErrorHandler;
import it.unina.bugboard.util.UtenteSession;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class CommentoService {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    // per ottenere i commenti legati ad una issue
    public List<Commento> getCommentiByIssue(Long issueId) throws IOException, InterruptedException, BugBoardException {
        String url = AppConfig.API_BASE_URL + "/issues/" + issueId + "/commenti";

        HttpRequest request = getAuthRequest(url).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);

        return mapper.readValue(response.body(), new TypeReference<List<Commento>>() {});
    }

    // per rilasciare un commento ad una issue
    public Commento createCommento(String testo, Long issueId) throws IOException, InterruptedException, BugBoardException {
        Commento nuovoCommento = new Commento();
        nuovoCommento.setTesto(testo);

        String jsonBody = mapper.writeValueAsString(nuovoCommento);
        String url = AppConfig.API_BASE_URL + "/issues/" + issueId + "/commenti";

        HttpRequest request = getAuthRequest(url)
                .header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);

        return mapper.readValue(response.body(), Commento.class);
    }

    // per eliminare un commento
    public void eliminaCommento(Long idCommento) throws IOException, InterruptedException, BugBoardException {
        String url = AppConfig.API_BASE_URL + "/commenti/" + idCommento;

        HttpRequest request = getAuthRequest(url).DELETE().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);
    }

    // Metodo helper privato
    private HttpRequest.Builder getAuthRequest(String uri) {
        String token = UtenteSession.getInstance().getToken();
        return HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json");
    }
}
