package it.unina.bugboard.controller;

import it.unina.bugboard.dto.CommentoDTO;
import it.unina.bugboard.service.CommentoService;
import it.unina.bugboard.service.UtenteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CommentoController {

    private final CommentoService commentoService;
    private final UtenteService utenteService;

    public CommentoController(CommentoService commentoService, UtenteService utenteService) {
        this.commentoService = commentoService;
        this.utenteService = utenteService;
    }

    @PostMapping("/issues/{idIssue}/commenti")
    public ResponseEntity<CommentoDTO> creaCommento(@Valid @RequestBody CommentoDTO dto, @PathVariable("idIssue") Long issueId, Authentication authentication) {
        Long autoreId = getUserIdFromAuth(authentication);
        CommentoDTO commentoCreato = commentoService.creaNuovoCommento(dto, autoreId, issueId);
        return ResponseEntity.status(HttpStatus.CREATED).body(commentoCreato);
    }

    @GetMapping("/issues/{idIssue}/commenti")
    public ResponseEntity<List<CommentoDTO>> getByIssue(@PathVariable("idIssue") Long issueId) {
        return ResponseEntity.ok(commentoService.getCommentoByIdIssue(issueId));
    }

    @DeleteMapping("/commenti/{id}")
    public ResponseEntity<CommentoDTO> eliminaCommento(@PathVariable Long id, Authentication authentication) {
        Long utenteLoggatoId = getUserIdFromAuth(authentication);
        CommentoDTO commentoEliminato = commentoService.eliminaCommento(id, utenteLoggatoId);
        return ResponseEntity.ok(commentoEliminato);
    }

    // Metodo Helper
    private Long getUserIdFromAuth(Authentication authentication) {
        if (authentication == null) return null;
        String email = authentication.getName();
        return utenteService.getIdByEmail(email);
    }
}
