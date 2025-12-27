package it.unina.bugboard.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.unina.bugboard.config.AppConfig;
import it.unina.bugboard.exception.BugBoardException;
import it.unina.bugboard.model.Issue;
import it.unina.bugboard.util.ApiErrorHandler;
import it.unina.bugboard.util.UtenteSession;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class IssueService {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static final String BASE_URI = AppConfig.API_BASE_URL + "/issues";

    // inserimentoIssue
    public Issue createIssue(Issue issue) throws IOException, InterruptedException, BugBoardException {
        String jsonBody = mapper.writeValueAsString(issue);

        HttpRequest request = getAuthRequest(BASE_URI)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);
        return mapper.readValue(response.body(), Issue.class);
    }

    // Questo chiama il backend su /api/issues/{id} che restituisce l'immagine COMPLETA
    public Issue getIssueById(Long idIssue) throws IOException, InterruptedException, BugBoardException {
        String url = AppConfig.API_BASE_URL+ "/" +idIssue;
        HttpRequest request = getAuthRequest(url).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);
        return mapper.readValue(response.body(), Issue.class);
    }

    public List<Issue> getOwnIssues() throws IOException, InterruptedException, BugBoardException {
        HttpRequest request = getAuthRequest(BASE_URI + "/own-issues")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);
        return mapper.readValue(response.body(), new TypeReference<List<Issue>>() {});
    }

    // visualizzazioneAllIssues
    public List<Issue> getAllIssues() throws IOException, InterruptedException, BugBoardException {
        HttpRequest request = getAuthRequest(BASE_URI)
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);
        return mapper.readValue(response.body(), new TypeReference<List<Issue>>() {});
    }

    // deleteIssue
    public void deleteIssue(Issue issue) throws IOException, InterruptedException, BugBoardException {
        HttpRequest request = getAuthRequest(BASE_URI + "/" + issue.getIdIssue())
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);
    }

    // avanzaStato
    public void avanzaStato(Issue issue) throws IOException, InterruptedException, BugBoardException {
        HttpRequest request = getAuthRequest(BASE_URI + "/" + issue.getIdIssue() + "/stato")
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);

        Issue issueAggiornata = mapper.readValue(response.body(), Issue.class);
        if (issueAggiornata != null) {
            issue.setStato(issueAggiornata.getStato());
        }
    }

    // Metodi private helper
    private HttpRequest.Builder getAuthRequest(String uri) {
        String token = UtenteSession.getInstance().getToken();
        return HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json");
    }
}