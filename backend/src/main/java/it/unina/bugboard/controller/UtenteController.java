package it.unina.bugboard.controller;

import it.unina.bugboard.dto.UtenteDTO;
import it.unina.bugboard.service.UtenteService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/utenti")
public class UtenteController {

    private final UtenteService utenteService;

    public UtenteController(UtenteService utenteService) {
        this.utenteService = utenteService;
    }

    @GetMapping("/me")      // Restituisce il profilo loggato (Utile al FrontEnd dopo il login)
    public ResponseEntity<UtenteDTO> getMyProfile(Authentication authentication) {
        String email = authentication.getName();
        Long myId = utenteService.getIdByEmail(email);
        return ResponseEntity.ok(utenteService.getUtenteById(myId));
    }

    @GetMapping
    public ResponseEntity<List<UtenteDTO>> getAll() {
        return ResponseEntity.ok(utenteService.getAllUtenti());
    }

    @GetMapping("/{id}")    // Restituisce un utente specifico per id
    public ResponseEntity<UtenteDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(utenteService.getUtenteById(id));
    }

    @PatchMapping("/{id}/password")     // PatchMapping (a differenza di PutMapping) modifica solo una parte della risorsa (in questo caso la password)
    public ResponseEntity<UtenteDTO> cambiaPassword(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String vecchiaPassword = payload.get("vecchiaPassword");    // Il json dovrà essere esattamente vecchiaPassword
        String nuovaPassword = payload.get("nuovaPassword");        // Il json dovrà essere esattamente nuovaPassword

        UtenteDTO utenteAggiornato = utenteService.modificaPassword(id, vecchiaPassword, nuovaPassword);
        return ResponseEntity.ok(utenteAggiornato);
    }

    @PostMapping
    public ResponseEntity<UtenteDTO> creaUtente(@RequestBody UtenteDTO nuovoUtente, Authentication authentication) {
        String emailAdmin = authentication.getName();
        Long idAdmin = utenteService.getIdByEmail(emailAdmin);
        UtenteDTO created = utenteService.creaNuovaUtenza(nuovoUtente, idAdmin);
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<UtenteDTO> eliminaUtente(@PathVariable Long id) {
        return ResponseEntity.ok(utenteService.eliminaUtente(id));
    }

}
