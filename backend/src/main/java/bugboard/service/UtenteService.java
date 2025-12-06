package bugboard.service;

import bugboard.dto.UtenteDTO;
import bugboard.exception.InvalidCredentialsException;
import bugboard.exception.PermissionDeniedException;
import bugboard.exception.ResourceAlreadyExistsException;
import bugboard.exception.ResourceNotFoundException;
import bugboard.model.Utente;
import bugboard.repositoryInt.UtenteRepositoryInt;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UtenteService {

    private final UtenteRepositoryInt utenteRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor Injection (Invece di @Autowired sui campi)
    // Rende la classe testabile e le dipendenze chiare (e finali).
    public UtenteService(UtenteRepositoryInt utenteRepository, PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional // Se qualcosa fallisce il DB torna indietro (rollback)
    public UtenteDTO creaNuovaUtenza(UtenteDTO datiNuovoUtente, Long idRichiedente) {
        verificaPermessiAmministratore(idRichiedente);
        validaMailUnica(datiNuovoUtente.getEmail());
        Utente nuovoUtente = costruisciNuovoUtente(datiNuovoUtente);
        Utente utenteSalvatoConId = utenteRepository.save(nuovoUtente);

        return UtenteDTO.fromEntity(utenteSalvatoConId);
    }

    public UtenteDTO getUtenteById(Long id) {
        Utente utente = trovaUtenteOErrore(id);
        return UtenteDTO.fromEntity(utente);
    }

    public List<UtenteDTO> getAllUtenti() {
         return utenteRepository.findAll()
            .stream()
            .map(UtenteDTO::fromEntity)
            .toList();
    }

    // Metodo necessario per prelevare dai token l'id di un utente
    public Long getIdByEmail(String email){
        return utenteRepository.findByEmail(email)
                .map(Utente::getIdUtente)
                .orElseThrow( () -> new ResourceNotFoundException("Utente", "email", email));
    }

    public UtenteDTO autenticaUtente(String email, String passwordInChiaro) {
        Utente utente = utenteRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Credenziali non valide"));

        controllaPassword(passwordInChiaro, utente.getPassword());

        return UtenteDTO.fromEntity(utente);
    }

    @Transactional
    public UtenteDTO aggiornaDatiUtente(Long id, UtenteDTO dto) {
        Utente utente = trovaUtenteOErrore(id);
        validaCambioEmail(utente, dto.getEmail());
        Utente utenteAggiornato = applicaModificheESalva(utente, dto);

        return UtenteDTO.fromEntity(utenteAggiornato);
    }

    @Transactional
    public UtenteDTO modificaPassword(Long id, String vecchiaPassword, String nuovaPassword) {
        Utente utente = trovaUtenteOErrore(id);
        controllaPassword(vecchiaPassword, utente.getPassword());
        String nuovaPasswordHash = passwordEncoder.encode(nuovaPassword);
        utente.cambiaPassword(nuovaPasswordHash);
        Utente utenteSalvato = utenteRepository.save(utente);

        return UtenteDTO.fromEntity(utenteSalvato);
    }

    // Funzione di eliminaUtente (in caso la rimuoviamo/modifichiamo)
    // Dichiarare eliminaUtente di tipo UtenteDTO rende il codice più testabile con jUnit
    // (asserzione diretta sul dato)
    @Transactional
    public UtenteDTO eliminaUtente(Long id){
        Utente utenteDaCancellare = trovaUtenteOErrore(id);
        utenteRepository.delete(utenteDaCancellare);

        // Restituiamo l'utente cancellato al frontend
        return UtenteDTO.fromEntity(utenteDaCancellare);
    }

    // Ci servirà con IssueService (reporter) e CommentoService (autore)
    protected Utente getEntityById(Long id) {
        return trovaUtenteOErrore(id);
    }

    // Metodi privati Helper
    private boolean verificaPermessiAmministratore(Long idRichiedente) {
        Utente richiedente = trovaUtenteOErrore(idRichiedente);
        if (!richiedente.isAmministratore()) {
            throw new PermissionDeniedException("Operazione non consentita: Solo un Amministratore può creare utenze.");
        }
        return true;
    }

    private boolean validaMailUnica(String email) {
        if (utenteRepository.existsByEmail(email)) {
            throw new ResourceAlreadyExistsException("Utente", "email", email);
        }
        return true;
    }

    private boolean controllaPassword(String passwordInChiaro, String passwordHash) {
        if (!passwordEncoder.matches(passwordInChiaro, passwordHash)) {
            throw new InvalidCredentialsException("Credenziali non valide");
        }
        return true;
    }

    private Utente trovaUtenteOErrore(Long id) {
        return utenteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utente", "id", id));
    }

    private Utente costruisciNuovoUtente(UtenteDTO dto) {
        String passwordCriptata = passwordEncoder.encode(dto.getPassword());
        return new Utente(dto.getNome(), dto.getCognome(), dto.getEmail(), passwordCriptata, dto.getRuolo());
    }

    private boolean validaCambioEmail(Utente utenteCorrente, String nuovaEmail) {
        if (nuovaEmail == null || nuovaEmail.isBlank() || nuovaEmail.equals(utenteCorrente.getEmail())) {
            return true;
        }
        return validaMailUnica(nuovaEmail);
    }

    private Utente applicaModificheESalva(Utente utente, UtenteDTO dto) {
        boolean modificato = utente.aggiornaProfilo(dto.getNome(), dto.getCognome(), dto.getEmail());
        if (modificato) {
            return utenteRepository.save(utente);
        }
        return utente;
    }
}