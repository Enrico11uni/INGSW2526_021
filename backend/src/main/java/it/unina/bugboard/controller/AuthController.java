package it.unina.bugboard.controller;

import it.unina.bugboard.dto.UtenteDTO;
import it.unina.bugboard.service.UtenteService;
import it.unina.bugboard.service.JWTService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UtenteService utenteService;
    private final JWTService jwtService;

    public AuthController(UtenteService utenteService, JWTService jwtService) {
        this.utenteService = utenteService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")  // Login (Pubblico)
    public ResponseEntity<Map<String, Object>> login(@RequestBody UtenteDTO loginRequest) {
        UtenteDTO utenteLoggato = utenteService.autenticaUtente(loginRequest.getEmail(), loginRequest.getPassword());
        String token = jwtService.generateToken(utenteLoggato.getEmail());
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("utente", utenteLoggato);  // La password non torna grazie a WRITE_ONLY
        return ResponseEntity.ok(response);
    }

    @PostMapping("/registra")   // Registrazione (Protetta - solo AMMINISTRATORE)
    public ResponseEntity<UtenteDTO> registra(@Valid @RequestBody UtenteDTO nuovoUtente, Authentication authentication) {
        Long adminId = getUserIdFromAuth(authentication);
        UtenteDTO utenteCreato = utenteService.creaNuovaUtenza(nuovoUtente, adminId);
        return ResponseEntity.status(HttpStatus.CREATED).body(utenteCreato);
    }

    // Metodo Helper
    // Estrae l'id dell'utente loggato partendo dall'oggetto authentication (lo estrae dal token)
    private Long getUserIdFromAuth(Authentication authentication) {
        if (authentication == null) return null;
        String email = authentication.getName();
        return utenteService.getIdByEmail(email);
    }

}
