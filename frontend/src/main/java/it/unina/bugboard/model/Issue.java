package it.unina.bugboard.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Issue {

    private Long idIssue;
    private String titolo;
    private String descrizione;
    private Tipologia tipo;
    private StatoIssue stato;
    private Priorita priorita;
    private byte[] immagine;
    private LocalDateTime dataCreazione;
    private Long reporterId;
    private String reporterNome;

    public Issue() {}

    public Issue(String titolo, String descrizione, Tipologia tipo, Priorita priorita, byte[] immagine) {
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.tipo = tipo;
        this.stato = StatoIssue.TODO;
        this.priorita = priorita;
        this.immagine = immagine;
    }

    // Getter e Setter
    public Long getIdIssue() { return idIssue; }
    public void setIdIssue(Long idIssue) { this.idIssue = idIssue; }

    public String getTitolo() { return titolo; }
    public void setTitolo(String titolo) { this.titolo = titolo; }

    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }

    public Tipologia getTipo() { return tipo; }
    public void setTipo(Tipologia tipo) { this.tipo = tipo; }

    public StatoIssue getStato() { return stato; }
    public void setStato(StatoIssue stato) {this.stato = stato; }

    public Priorita getPriorita() { return priorita; }
    public void setPriorita(Priorita priorita) { this.priorita = priorita; }

    public byte[] getImmagine() { return immagine; }
    public void setImmagine(byte[] immagine) { this.immagine = immagine; }

    public LocalDateTime getDataCreazione() { return dataCreazione; }
    public void setDataCreazione(LocalDateTime dataCreazione) { this.dataCreazione = dataCreazione; }

    public Long getReporterId() { return reporterId; }
    public void setReporterId(Long reporterId) { this.reporterId = reporterId; }

    public String getReporterNome() { return reporterNome; }
    public void setReporterNome(String reporterNome) { this.reporterNome = reporterNome; }

}
