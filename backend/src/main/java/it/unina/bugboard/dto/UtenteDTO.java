package it.unina.bugboard.dto;

import it.unina.bugboard.model.Utente;
import it.unina.bugboard.model.Ruolo;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public class UtenteDTO {

    private Long idUtente;
    @NotBlank(message = "Il nome è obbligatorio")
    private String nome;
    @NotBlank(message = "Il cognome è obbligatorio")
    private String cognome;
    @NotBlank(message = "L'email è obbligatoria")
    @Email(message = "Formato email non valido")
    private String email;
    @Size(min = 8, message = "La password deve avere almeno 8 caratteri")
    @Pattern(
            regexp = "^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_]).*$",
            message = "La password deve contenere una maiuscola, una minuscola, un numero e un carattere speciale"
    )
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)      // La password arriva ma non torna indietro
    private String password; // Usato solo in ingresso dal Frontend. In uscita sarà null
    private Ruolo ruolo;

    public UtenteDTO() {
        // Costruttore vuoto necessario per la serializzazione/deserializzazione JSON
    }

    public UtenteDTO(Long idUtente, String nome, String cognome, String email, String password, Ruolo ruolo) {
        this.idUtente = idUtente;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
        this.ruolo = ruolo;
    }

    public static UtenteDTO fromEntity(Utente utente) {
        return new UtenteDTO(utente.getIdUtente(), utente.getNome(), utente.getCognome(), utente.getEmail(),null, utente.getRuolo());
    }

    // Getter e Setter
    public Long getId() { return idUtente; }
    public void setId(Long id) { this.idUtente = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCognome() { return cognome; }
    public void setCognome(String cognome) { this.cognome = cognome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Ruolo getRuolo() { return ruolo; }
    public void setRuolo(Ruolo ruolo) { this.ruolo = ruolo; }

}
