package it.unina.bugboard.dto;

import it.unina.bugboard.model.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public class IssueDTO {

    // Impostiamo come "readOnly" i campi che non posso essere modificati dal Client
    // idIssue, Data, NomeReporter (che sono a carico del Server)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long idIssue;

    @NotBlank(message = "Il titolo non può essere vuoto")
    @Size(max = 100, message = "Il titolo è troppo lungo (max 100 caratteri)")
    private String titolo;

    @NotBlank(message = "La descrizione è obbligatoria")
    @Size(max = 5000, message = "La descrizione è troppo lunga (max 5000 caratteri)")
    private String descrizione;

    @NotNull(message = "Devi selezionare la tipologia del problema")
    private Tipologia tipo;
    private StatoIssue stato;

    @NotNull(message = "Seleziona una priorità")
    private Priorita priorita;

    private byte[] immagine;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dataCreazione;
    private Long reporterId;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String reporterNome;

    public IssueDTO() {}

    public static IssueDTO fromEntity(Issue issue) {
        IssueDTO dto = new IssueDTO();
        dto.setIdIssue(issue.getIdIssue());
        dto.setTitolo(issue.getTitolo());
        dto.setDescrizione(issue.getDescrizione());
        dto.setTipo(issue.getTipo());
        dto.setStato(issue.getStato());
        dto.setPriorita(issue.getPriorita());
        dto.setImmagine(issue.getImmagine());
        dto.setDataCreazione(issue.getDataCreazione());

        // Per il reporter prendiamo solo i dati sicuri e utili
        mapReporter(dto, issue.getReporter());

        return dto;
    }

    // Mette l'immagine a NULL per rendere il JSON leggerissimo e veloce.
    public static IssueDTO fromEntityLite(Issue issue) {
        IssueDTO dto = new IssueDTO();
        dto.setIdIssue(issue.getIdIssue());
        dto.setTitolo(issue.getTitolo());
        dto.setDescrizione(issue.getDescrizione());
        dto.setTipo(issue.getTipo());
        dto.setStato(issue.getStato());
        dto.setPriorita(issue.getPriorita());

        dto.setImmagine(null);

        dto.setDataCreazione(issue.getDataCreazione());
        mapReporter(dto, issue.getReporter());
        return dto;
    }

    private static void mapReporter(IssueDTO dto, Utente reporter) {
        if (reporter != null) {
            dto.setReporterId(reporter.getIdUtente());
            dto.setReporterNome(reporter.getNome() + " " + reporter.getCognome());
        }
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
