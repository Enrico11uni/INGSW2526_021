package it.unina.bugboard.service;

import it.unina.bugboard.dto.CommentoDTO;
import it.unina.bugboard.model.Commento;
import it.unina.bugboard.model.Issue;
import it.unina.bugboard.model.Utente;
import it.unina.bugboard.repositoryInt.CommentoRepositoryInt;
import org.springframework.stereotype.Service;
import it.unina.bugboard.exception.ResourceNotFoundException;
import it.unina.bugboard.exception.PermissionDeniedException;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CommentoService {

    private final CommentoRepositoryInt commentoRepository;
    private final UtenteService utenteService;
    private final IssueService issueService;

    // Constructor Injection (Invece di @Autowired sui campi)
    // Rende la classe testabile e le dipendenze chiare (e finali).
    public CommentoService(CommentoRepositoryInt commentoRepository, UtenteService utenteService, IssueService issueService){
        this.commentoRepository = commentoRepository;
        this.utenteService = utenteService;
        this.issueService = issueService;
    }

    @Transactional
    public CommentoDTO creaNuovoCommento(CommentoDTO commentoDTO, Long idAutore, Long idIssue){
        Utente autore = utenteService.getEntityById(idAutore);
        Issue issueCommento = issueService.getEntityById(idIssue);
        Commento nuovoCommento = costruisciNuovoCommento(commentoDTO, autore, issueCommento);

        issueCommento.aggiungiCommento(nuovoCommento); // Aggiornamento elencoCommenti dell'issue
        Commento commentoSalvato = commentoRepository.save(nuovoCommento);

        // Restituisce un oggetto DTO con solo i dati da trasmettere mediante Http
        return CommentoDTO.fromEntity(commentoSalvato);
    }

    // get per ottenere tutti i commenti associati ad una issue
    public List<CommentoDTO> getCommentoByIdIssue(Long idIssue){
        Issue issue = issueService.getEntityById(idIssue);
        return commentoRepository.findByIssueOrderByDataCreazioneAsc(issue)
                .stream()
                .map(CommentoDTO::fromEntity)
                .toList();
    }

    // Per il futuro: se si vuole aggiungere un getCommentoByAutore, per vedere tutti i propri commenti

    @Transactional
    public CommentoDTO eliminaCommento(Long idCommento, Long idUtenteLoggato){
        Commento commentoDaCancellare = trovaCommento(idCommento);
        Utente utenteLoggato = utenteService.getEntityById(idUtenteLoggato);
        verificaPermessiCancellazioneCommento(commentoDaCancellare, utenteLoggato);

        Issue issuePadre = commentoDaCancellare.getIssue();
        if(issuePadre!=null){
            issuePadre.rimuoviCommento(commentoDaCancellare); // Aggiornamento elencoCommenti issue
        }

        commentoRepository.delete(commentoDaCancellare);

        return CommentoDTO.fromEntity(commentoDaCancellare);
    }

    // Metodi privati Helper
    private Commento costruisciNuovoCommento(CommentoDTO commentoDTO, Utente autore, Issue issue){
        return new Commento(commentoDTO.getTesto(), autore, issue);
    }

    private Commento trovaCommento(Long id){
        return commentoRepository.findById(id)
                .orElseThrow( () -> new ResourceNotFoundException("Commento non trovato nel sistema."));
    }

    private boolean verificaPermessiCancellazioneCommento(Commento commento, Utente utente){
        Utente autore = commento.getAutore();

        boolean isAutore = autore.getIdUtente().equals(utente.getIdUtente());
        boolean isAmministratore = utente.isAmministratore();

        if(!isAutore && !isAmministratore){
            throw new PermissionDeniedException("Non hai i permessi necessari per eliminare questo commento.");
        }

        return true;
    }
}
