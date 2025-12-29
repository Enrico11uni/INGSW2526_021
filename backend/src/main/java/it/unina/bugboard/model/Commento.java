package it.unina.bugboard.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
public class Commento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCommento;
    @Column(nullable = false, length = 2000)
    private String testo;
    private final LocalDateTime dataCreazione;
    @ManyToOne
    @JoinColumn(name = "autore_id", nullable = false)
    private Utente autore;
    @ManyToOne
    @JoinColumn(name = "issue_id", nullable = false)
    private Issue issue;

    public Commento() {
        this.dataCreazione = LocalDateTime.now((ZoneId.of("Europe/Rome")));
    }

    public Commento(String testo, Utente autore, Issue issue) {
        this();
        if(testo != null) this.testo = testo.strip();
        this.autore = autore;
        this.issue = issue;
    }

    // Getter
    public Long getIdCommento() {
        return idCommento;
    }

    public String getTesto() {
        return testo;
    }

    public LocalDateTime getDataCreazione() {
        return dataCreazione;
    }

    public Utente getAutore() {
        return autore;
    }

    public Issue getIssue() {
        return issue;
    }

    // Setter per Issue (richiamato all'interno di Issue)
    public Commento setIssue(Issue issue) {
        this.issue = issue;
        return this;
    }

}
