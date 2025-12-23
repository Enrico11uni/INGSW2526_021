package it.unina.bugboard.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.unina.bugboard.config.AppConfig;
import it.unina.bugboard.model.DashboardStats;
import it.unina.bugboard.exception.BugBoardException;
import it.unina.bugboard.util.ApiErrorHandler;
import it.unina.bugboard.util.UtenteSession;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class DashboardService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public DashboardStats getDashboardStats() throws IOException, InterruptedException, BugBoardException{
        String token = UtenteSession.getInstance().getToken();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.API_BASE_URL + "/dashboard/stats"))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ApiErrorHandler.handleResponse(response);
        return mapper.readValue(response.body(), DashboardStats.class);
    }
}
