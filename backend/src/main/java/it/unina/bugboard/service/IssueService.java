package it.unina.bugboard.service;

import it.unina.bugboard.dto.IssueDTO;
import it.unina.bugboard.dto.StatsDTO;
import it.unina.bugboard.exception.ResourceNotFoundException;
import it.unina.bugboard.exception.ResourceAlreadyExistsException;
import it.unina.bugboard.exception.PermissionDeniedException;
import it.unina.bugboard.model.*;
import it.unina.bugboard.repositoryInt.IssueRepositoryInt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class IssueService {

    private final IssueRepositoryInt issueRepository;
    private final UtenteService utenteService;

    public IssueService(IssueRepositoryInt issueRepository, UtenteService utenteService) {
        this.issueRepository = issueRepository;
        this.utenteService = utenteService;
    }

    @Transactional
    public IssueDTO creaNuovaIssue(IssueDTO issueDTO, String emailReporter) {
        Long idReporter = utenteService.getIdByEmail(emailReporter);
        Utente reporter = utenteService.getEntityById(idReporter);
        verifyUniqueIssue(issueDTO.getTitolo(), reporter);
        Issue nuovaIssue = costruisciNuovaIssue(issueDTO, reporter);
        Issue issueSalvata = issueRepository.save(nuovaIssue);
        return IssueDTO.fromEntity(issueSalvata);
    }

    @Transactional(readOnly = true)
    public IssueDTO getIssueById(Long idIssue) {
        Issue issue = trovaIssue(idIssue);
        return IssueDTO.fromEntity(issue);
    }

    @Transactional(readOnly = true)
    public List<IssueDTO> getAllIssues() {
        return issueRepository.findAll()
                .stream()
                .map(IssueDTO::fromEntityLite)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IssueDTO> getIssuesByStato(StatoIssue stato) {
        return issueRepository.findByStato(stato)
                .stream()
                .map(IssueDTO::fromEntityLite)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IssueDTO> getIssuesByType(Tipologia tipo) {
        return issueRepository.findByTipo(tipo)
                .stream()
                .map(IssueDTO::fromEntityLite)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IssueDTO> getIssuesByPriority(Priorita priorita){
        return issueRepository.findByPriorita(priorita)
                .stream()
                .map(IssueDTO::fromEntityLite)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IssueDTO> getIssuesByIdReporter(String emailReporter){
        Long idReporter = utenteService.getIdByEmail(emailReporter);
        Utente reporter = utenteService.getEntityById(idReporter);
        return issueRepository.findByReporter(reporter)
                .stream()
                .map(IssueDTO::fromEntityLite)
                .toList();
    }

    @Transactional
    public IssueDTO modificaStatoIssue(Long idIssue){
        Issue issue = trovaIssue(idIssue);
        avanzaStato(issue);
        Issue issueAggiornata = issueRepository.save(issue);
        return IssueDTO.fromEntityLite(issueAggiornata);
    }

    @Transactional
    public IssueDTO eliminaIssue(Long idIssue, String emailUtente){
        Long idUtenteLoggato = utenteService.getIdByEmail(emailUtente);
        Issue issueDaCancellare = trovaIssue(idIssue);
        Utente utenteLoggato = utenteService.getEntityById(idUtenteLoggato);
        verificaPermessiCancellazioneIssue(issueDaCancellare, utenteLoggato);

        issueRepository.delete(issueDaCancellare);

        return IssueDTO.fromEntityLite(issueDaCancellare);
    }

    @Transactional(readOnly = true)
    public StatsDTO getStats(){
        long total = issueRepository.count();
        long todo  = issueRepository.countByStato(StatoIssue.TODO);
        long done = issueRepository.countByStato(StatoIssue.DONE);
        long bugs = issueRepository.countByTipo(Tipologia.BUG);
        long features = issueRepository.countByTipo(Tipologia.FEATURE);
        long docs = issueRepository.countByTipo(Tipologia.DOCUMENTATION);
        long questions = issueRepository.countByTipo(Tipologia.QUESTION);
        return new StatsDTO(total, todo, done, bugs, features, docs, questions);
    }

    protected Issue getEntityById(Long id) {
        return trovaIssue(id);
    }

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
        Utente reporter = issue.getReporter();
        boolean isReporter = reporter.getIdUtente().equals(utente.getIdUtente());
        boolean isAmministratore = utente.isAmministratore();

        if(!isReporter && !isAmministratore){
            throw new PermissionDeniedException("Non hai permessi necessari per eliminare questa issue.");
        }
        return true;
    }

    private boolean avanzaStato(Issue issue) {
        switch (issue.getStato()) {
            case TODO:
                issue.iniziaLavorazione();
                break;
            case IN_PROGRESS:
                issue.risolvi();
                break;
            case DONE:
                issue.riapri();
                break;
        }
        return true;
    }
}