package it.unina.bugboard.service;

import it.unina.bugboard.dto.UtenteDTO;
import it.unina.bugboard.exception.*;
import it.unina.bugboard.model.Utente;
import it.unina.bugboard.repositoryInt.UtenteRepositoryInt;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class UtenteService {

    private final UtenteRepositoryInt utenteRepository;
    private final PasswordEncoder passwordEncoder;
    private static final String PASSWORD_PATTERN =
            "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_]).{8,}$";
    private static final Pattern pattern = Pattern.compile(PASSWORD_PATTERN);

    // Constructor Injection (Invece di @Autowired sui campi)
    // Rende la classe testabile e le dipendenze chiare (e finali).
    public UtenteService(UtenteRepositoryInt utenteRepository, PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UtenteDTO creaNuovaUtenza(UtenteDTO datiNuovoUtente, Long idRichiedente) {
        verificaPermessiAmministratore(idRichiedente);
        validaRobustezzaPassword(datiNuovoUtente.getPassword());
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
    public UtenteDTO modificaPassword(Long id, String vecchiaPassword, String nuovaPassword) {
        validaRobustezzaPassword(nuovaPassword);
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

    private void validaRobustezzaPassword(String password) {
        if (password == null || !pattern.matcher(password).matches()) {
            throw new InvalidInputException(
                    "La password deve avere almeno 8 caratteri, una maiuscola, una minuscola, un numero e un carattere speciale."
            );
        }
    }

    private Utente trovaUtenteOErrore(Long id) {
        return utenteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utente", "id", id));
    }

    private Utente costruisciNuovoUtente(UtenteDTO dto) {
        String passwordCriptata = passwordEncoder.encode(dto.getPassword());
        return new Utente(dto.getNome(), dto.getCognome(), dto.getEmail(), passwordCriptata, dto.getRuolo());
    }

}