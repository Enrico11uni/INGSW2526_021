package bugboard.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idIssue;
    @Column(nullable = false)
    private String titolo;
    @Column(nullable = false, length = 5000)
    private String descrizione;
    @Enumerated(EnumType.STRING)
    private Tipologia tipo;
    @Enumerated(EnumType.STRING)
    private StatoIssue stato;
    @Enumerated(EnumType.STRING)
    private Priorita priorita;
    @Lob
    private byte[] immagine;
    private LocalDateTime dataCreazione;
    @ManyToOne
    @JoinColumn(name = "reporter_id", nullable = false)
    private Utente reporter;
    @OneToMany(mappedBy = "issue", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Commento> elencoCommenti;

    public Issue() {
        // Inizializzazione sicura per evitare NullPointerException
        this.stato = StatoIssue.TODO;
        this.dataCreazione = LocalDateTime.now();
        this.elencoCommenti = new ArrayList<>();
    }

    public Issue(String titolo, String descrizione, Tipologia tipo, Priorita priorita, byte[] immagine, Utente reporter) {
        this(); // Richiama il costruttore di default
        if(titolo != null) this.titolo = titolo.strip();
        if(descrizione != null) this.descrizione = descrizione.strip();
        this.tipo = tipo;
        this.priorita = priorita;
        this.immagine = immagine;
        this.reporter = reporter;
    }

    public boolean aggiornaDettagli(String nuovoTitolo, String nuovaDescrizione, Tipologia nuovoTipo, Priorita nuovaPriorita) {
        boolean modificato = false;

        if(aggiornaTitolo(nuovoTitolo)) modificato = true;
        if(aggiornaDescrizione(nuovaDescrizione)) modificato = true;
        if(aggiornaTipo(nuovoTipo)) modificato = true;
        if(aggiornaPriorita(nuovaPriorita)) modificato = true;

        return modificato;
    }

    private boolean aggiornaTitolo(String nuovoTitolo) {
        if(nuovoTitolo != null && !nuovoTitolo.isBlank()) {
            this.titolo = nuovoTitolo.strip();
            return true;
        }
        return false;
    }

    private boolean aggiornaDescrizione(String nuovaDescrizione) {
        if(nuovaDescrizione != null && !nuovaDescrizione.isBlank()) {
            this.descrizione = nuovaDescrizione.strip();
            return true;
        }
        return false;
    }

    private boolean aggiornaTipo(Tipologia nuovoTipo) {
        if(nuovoTipo != null) {
            this.tipo = nuovoTipo;
            return true;
        }
        return false;
    }

    private boolean aggiornaPriorita(Priorita nuovaPriorita) {
        if(nuovaPriorita != null) {
            this.priorita = nuovaPriorita;
            return true;
        }
        return false;
    }

    public Issue iniziaLavorazione() {
        this.stato = StatoIssue.IN_PROGRESS;
        return this;
    }

    public Issue risolvi() {
        this.stato = StatoIssue.DONE;
        return this;
    }

    public Issue riapri() {
        this.stato = StatoIssue.TODO;
        return this;
    }

    public Issue cambiaImmagine(byte[] nuovaImmagine) {
        this.immagine = nuovaImmagine;
        return this;
    }

    public Issue aggiungiCommento(Commento nuovoCommento) {
        this.elencoCommenti.add(nuovoCommento);
        nuovoCommento.setIssue(this);
        return this;
    }

    public Issue rimuoviCommento(Commento commentoDaRimuovere) {
        this.elencoCommenti.remove(commentoDaRimuovere);
        commentoDaRimuovere.setIssue(null);
        return this;
    }

    // Getter
    public Long getIdIssue() {
        return idIssue;
    }

    public String getTitolo() {
        return titolo;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public Tipologia getTipo() {
        return tipo;
    }

    public StatoIssue getStato() {
        return stato;
    }

    public Priorita getPriorita() {
        return priorita;
    }

    public byte[] getImmagine() {
        return immagine;
    }

    public LocalDateTime getDataCreazione() {
        return dataCreazione;
    }

    public Utente getReporter() {
        return reporter;
    }

    public List<Commento> getElencoCommenti() {
        return elencoCommenti;
    }

}