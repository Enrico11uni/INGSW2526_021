package it.unina.bugboard.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Commento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCommento;
    @Column(nullable = false, length = 2000)
    private String testo;
    private LocalDateTime dataCreazione;
    @ManyToOne
    @JoinColumn(name = "autore_id", nullable = false)
    private Utente autore;
    @ManyToOne
    @JoinColumn(name = "issue_id", nullable = false)
    private Issue issue;

    public Commento() {
        this.dataCreazione = LocalDateTime.now();
    }

    public Commento(String testo, Utente autore, Issue issue) {
        this();
        if(testo != null) this.testo = testo.strip();
        this.autore = autore;
        this.issue = issue;
    }

    // Si potrebbe eliminare, non viene mai richiamata e
    // non abbiamo previsto la possibilità di modificare un commento
    /* public boolean correggiTesto(String nuovoTesto) {
        if(nuovoTesto != null && !nuovoTesto.isBlank()) {
            this.testo = nuovoTesto.strip();
            return true;
        }
        return false;
    } */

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

    // Setter per Issue
    public Commento setIssue(Issue issue) {
        this.issue = issue;
        return this;
    }

}
