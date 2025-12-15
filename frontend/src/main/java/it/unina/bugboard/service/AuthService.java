package it.unina.bugboard.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.unina.bugboard.config.AppConfig;
import it.unina.bugboard.model.Utente;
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

    public boolean login(String email, String password) throws IOException, InterruptedException {

        String jsonBody = creaJsonLogin(email, password);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.API_BASE_URL + "/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return elaboraRispostaLogin(response);
    }

    public void logout(){
        UtenteSession.getInstance().pulisciSessione();
    }


    // Metodi privati helper

    private String creaJsonLogin(String email, String password) throws JsonProcessingException {
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email",email);
        credentials.put("password",password);
        return mapper.writeValueAsString(credentials);
    }

    private boolean elaboraRispostaLogin(HttpResponse<String> response) throws JsonProcessingException {
        if(response.statusCode()!=200){
            return false;
        }

        JsonNode rootNode = mapper.readTree(response.body());

        String token = estraiToken(rootNode);
        Utente utente = estraiUtente(rootNode);

        if(token!=null && !token.isEmpty() && utente!=null){
            UtenteSession.getInstance().impostaSessione(utente, token);
            return true;
        }

        return false;
    }

    private String estraiToken(JsonNode node){
        if(node.has("token")){
            return node.get("token").asText();
        }
        return null;
    }

    private Utente estraiUtente(JsonNode node) throws JsonProcessingException{
        if(node.has("utente")){
            return mapper.treeToValue(node.get("Utente"),Utente.class);
        }
        return null;
    }
}
