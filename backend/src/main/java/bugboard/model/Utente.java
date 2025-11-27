package bugboard.model;

import jakarta.persistence.*;

@Entity
public class Utente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUtente;
    private String nome;
    private String cognome;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(nullable = false)
    private String password;
    @Enumerated(EnumType.STRING)
    private Ruolo ruolo;


    public Utente() {}

    public Utente(String nome, String cognome, String email, String password, Ruolo ruolo) {
        if(nome != null) this.nome = nome.strip();
        if(cognome != null) this.cognome = cognome.strip();
        if(email != null) this.email = email.strip();
        this.password = password;
        this.ruolo = ruolo;
    }

    public boolean aggiornaProfilo(String nuovoNome, String nuovoCognome, String nuovaEmail) {
        boolean modificato = false;

        if(aggiornaNome(nuovoNome)) modificato = true;
        if(aggiornaCognome(nuovoCognome)) modificato = true;
        if(aggiornaEmail(nuovaEmail)) modificato = true;

        return modificato;
    }

    private boolean aggiornaNome(String nuovoNome) {
        if(nuovoNome != null && !nuovoNome.isBlank()) {
            this.nome = nuovoNome.strip();
            return true;
        }
        return false;
    }

    private boolean aggiornaCognome(String nuovoCognome) {
        if(nuovoCognome != null && !nuovoCognome.isBlank()) {
            this.cognome = nuovoCognome.strip();
            return true;
        }
        return false;
    }

    private boolean aggiornaEmail(String nuovaEmail) {
        if(nuovaEmail != null && !nuovaEmail.isBlank()) {
            this.email = nuovaEmail.strip();
            return true;
        }
        return false;
    }

    public Utente cambiaPassword(String nuovaPasswordCriptata) {
        if(nuovaPasswordCriptata != null && !nuovaPasswordCriptata.isBlank()) {
            this.password = nuovaPasswordCriptata;
        }
        return this;
    }

    public boolean isAmministratore() {
        return this.ruolo == Ruolo.AMMINISTRATORE;
    }

    // Getter
    public Long getIdUtente() {
        return idUtente;
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Ruolo getRuolo() {
        return ruolo;
    }

}