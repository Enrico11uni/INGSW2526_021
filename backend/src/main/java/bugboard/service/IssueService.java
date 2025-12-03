package bugboard.service;

import bugboard.dto.*;
import bugboard.model.*;
import bugboard.repositoryInt.*;
import bugboard.exception.ResourceNotFoundException;
import bugboard.exception.ResourceAlreadyExistsException;
import bugboard.exception.PermissionDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class IssueService {

    private final IssueRepositoryInt issueRepository;
    private final UtenteService utenteService;

    // Constructor Injection (Invece di @Autowired sui campi)
    // Rende la classe testabile e le dipendenze chiare (e finali).
    public IssueService(IssueRepositoryInt issueRepository, UtenteService utenteService) {
        this.issueRepository = issueRepository;
        this.utenteService = utenteService;
    }

    @Transactional
    public IssueDTO creaNuovaIssue(IssueDTO issueDTO, Long idReporter) {
        Utente reporter = utenteService.getEntityById(idReporter);
        verifyUniqueIssue(issueDTO.getTitolo(), reporter);
        Issue nuovaIssue = costruisciNuovaIssue(issueDTO, reporter);
        Issue issueSalvata = issueRepository.save(nuovaIssue);

        // Restituisce un oggetto DTO con solo i dati da trasmettere mediante Http
        return IssueDTO.fromEntity(issueSalvata);
    }

    public IssueDTO getIssueById(Long idIssue) {
        Issue issue = trovaIssue(idIssue);
        return IssueDTO.fromEntity(issue);
    }

    public List<IssueDTO> getAllIssues() {
        List<Issue> listaIssue = issueRepository.findAll();
        verifyEmptyList(listaIssue);
        List<IssueDTO> listaIssueDTO = new ArrayList<>();

        for (Issue issue : listaIssue) {
            listaIssueDTO.add(IssueDTO.fromEntity(issue));
        }

        return listaIssueDTO;
    }

    // get filtro per "StatoIssue"
    public List<IssueDTO> getIssuesByStato(StatoIssue stato) {
        List<Issue> listaIssuePerStato = issueRepository.findByStato(stato);
        verifyEmptyList(listaIssuePerStato);

        return copyList(listaIssuePerStato);
    }

    // get filtro per "Tipologia"
    public List<IssueDTO> getIssuesByType(Tipologia tipo) {
        List<Issue> listaIssuePerTipo = issueRepository.findByTipo(tipo);
        verifyEmptyList(listaIssuePerTipo);

        return copyList(listaIssuePerTipo);
    }

    // get filtro per "Priorita"
    public List<IssueDTO> getIssuesByPriority(Priorita priorita){
        List<Issue> listaIssuePerPriorita = issueRepository.findByPriorita(priorita);
        verifyEmptyList(listaIssuePerPriorita);

        return copyList(listaIssuePerPriorita);
    }

    // get filtro per "Reporter"
    public List<IssueDTO> getIssuesByReporter(Long idReporter){
        Utente reporter = utenteService.getEntityById(idReporter);
        List<Issue> listaIssuePerReporter = issueRepository.findByReporter(reporter);
        verifyEmptyList(listaIssuePerReporter);

        return copyList(listaIssuePerReporter);
    }

    @Transactional
    public IssueDTO modificaStatoIssue(Long idIssue){
        Issue issue = trovaIssue(idIssue);
        if(issue.getStato()==StatoIssue.TODO)
            issue.iniziaLavorazione();
        else if(issue.getStato()==StatoIssue.IN_PROGRESS)
            issue.risolvi();
        else // stato = DONE
            issue.riapri();

        Issue issueAggiornata = issueRepository.save(issue);
        return IssueDTO.fromEntity(issueAggiornata);
    }

    @Transactional
    public IssueDTO eliminaIssue(Long idIssue, Long idUtenteLoggato){
        Issue issueDaCancellare = trovaIssue(idIssue);
        Utente utenteLoggato = utenteService.getEntityById(idUtenteLoggato);
        verificaPermessiCancellazioneIssue(issueDaCancellare, utenteLoggato);

        issueRepository.delete(issueDaCancellare);

        return IssueDTO.fromEntity(issueDaCancellare);
    }


    // Metodi privati Helper
    private Issue costruisciNuovaIssue(IssueDTO issueDTO, Utente reporter){
        return new Issue(issueDTO.getTitolo(), issueDTO.getDescrizione(), issueDTO.getTipo(), issueDTO.getPriorita(), issueDTO.getImmagine(), reporter);
    }

    private Issue trovaIssue(Long id){
        return issueRepository.findById(id)
                .orElseThrow( () -> new ResourceNotFoundException("Issue non trovata nel sistema."));
    }
    
    private boolean verifyUniqueIssue(String titolo, Utente reporter){
        if(issueRepository.existsByTitoloAndReporter(titolo, reporter)){
            throw new ResourceAlreadyExistsException("Issue","Titolo",titolo," reportato da: "+reporter.getNome());
        }
        return true;
    }

    private boolean verificaPermessiCancellazioneIssue(Issue issue, Utente utente){
        // Può cancellare un'issue solo l'utente che l'ha reportata (oppure un qualsiasi amministratore)
        Utente reporter = issue.getReporter();

        boolean isReporter = reporter.getIdUtente().equals(utente.getIdUtente());
        boolean isAmministratore = utente.isAmministratore();

        if(!isReporter && !isAmministratore){
            throw new PermissionDeniedException("Non hai permessi necessari per eliminare questa issue.");
        }

        return true;
    }

    private boolean verifyEmptyList(List<Issue> listaIssue){
        if(listaIssue.isEmpty()){
            throw new ResourceNotFoundException("Nessuna issue trovata nel sistema.");
        }

        return true;
    }

    private List<IssueDTO> copyList(List<Issue> listaIssue){
        List<IssueDTO> listaIssueDTO = new ArrayList<>();
        for(Issue issue : listaIssue){
            listaIssueDTO.add(IssueDTO.fromEntity(issue));
        }

        return listaIssueDTO;
    }

}
