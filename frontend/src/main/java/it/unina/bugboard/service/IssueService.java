package it.unina.bugboard.service;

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

public class IssueService {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final static String BASE_URI = AppConfig.API_BASE_URL + "/issues";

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

    // Metodi private helper
    private HttpRequest.Builder getAuthRequest(String uri) {
        String token = UtenteSession.getInstance().getToken();
        return HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json");
    }
}