package it.unina.bugboard.controller;

import it.unina.bugboard.dto.IssueDTO;
import it.unina.bugboard.dto.StatsDTO;
import it.unina.bugboard.model.Priorita;
import it.unina.bugboard.model.StatoIssue;
import it.unina.bugboard.model.Tipologia;
import it.unina.bugboard.service.IssueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.util.List;

@RestController
@RequestMapping("/api/issues")

public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @GetMapping("/stats") // Recupero di tutte le stats della dashboard
    public ResponseEntity<StatsDTO> getStats() {
        StatsDTO stats = issueService.getStats();
        return ResponseEntity.ok(stats);
    }

    @PostMapping // Creazione di una nuova risorsa (issue), "POST"
    public ResponseEntity<IssueDTO> createIssue(@Valid @RequestBody IssueDTO issueDto, Authentication authentication) {
        String userEmail = authentication.getName();
        IssueDTO createdIssue = issueService.creaNuovaIssue(issueDto, userEmail);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdIssue);
    }


    @GetMapping("/{idIssue}") // Recupero di una risorsa (issue) esistente, "GET"
    public ResponseEntity<IssueDTO> getIssueById(@PathVariable Long idIssue){
        IssueDTO issue = issueService.getIssueById(idIssue);
        return ResponseEntity.ok(issue);
    }

    @GetMapping //Recupero di tutte le risorse (issues) esistenti
    public ResponseEntity<List<IssueDTO>> getAllIssues(){
        List<IssueDTO> result = issueService.getAllIssues();
        return ResponseEntity.ok(result);
    }

    @GetMapping(params = "stato") // Recupero di tutte le risorse (issues) filtrate per stato
    public ResponseEntity<List<IssueDTO>> getAllIssuesByStato(@RequestParam StatoIssue stato){
        List<IssueDTO> elencoIssueByStato = issueService.getIssuesByStato(stato);
        return ResponseEntity.ok(elencoIssueByStato);
    }

    @GetMapping(params = "tipologia") // Recupero di tutte le risorse (issues) filtrate per tipologia
    public ResponseEntity<List<IssueDTO>> getAllIssuesByTipo(@RequestParam Tipologia tipo){
        List<IssueDTO> elencoIssuesByTipo = issueService.getIssuesByType(tipo);
        return ResponseEntity.ok(elencoIssuesByTipo);
    }

    @GetMapping(params = "priorita") // Recupero di tutte le risorse (issues) filtrate per priorita
    public ResponseEntity<List<IssueDTO>> getAllIssuesByPriorita(@RequestParam Priorita priorita){
        List<IssueDTO> elencoIssuesByPriorita = issueService.getIssuesByPriority(priorita);
        return ResponseEntity.ok(elencoIssuesByPriorita);
    }

    @GetMapping("/own-issues") // Recupero di tutte le proprie risorse (Issues)
    public ResponseEntity<List<IssueDTO>> getOwnIssues(Authentication authentication){
        String userEmail = authentication.getName();
        List<IssueDTO> elencoIssuesByReporter = issueService.getIssuesByIdReporter(userEmail);
        return ResponseEntity.ok(elencoIssuesByReporter);
    }

    @DeleteMapping("/{idIssue}")
    public ResponseEntity<IssueDTO> deleteIssue(@PathVariable Long idIssue, Authentication authentication){
        String userEmail = authentication.getName();
        IssueDTO deletedIssue = issueService.eliminaIssue(idIssue, userEmail);
        return ResponseEntity.ok(deletedIssue);
    }

    @PutMapping("/{idIssue}/stato")
    public ResponseEntity<IssueDTO> updateStato(@PathVariable Long idIssue){
        IssueDTO updatedIssue = issueService.modificaStatoIssue(idIssue);
        return ResponseEntity.ok(updatedIssue);
    }

}
