package it.unina.bugboard.dto;

import it.unina.bugboard.model.Commento;
import it.unina.bugboard.model.Issue;
import it.unina.bugboard.model.Utente;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class CommentoDTO {

    private Long idCommento;
    @NotBlank(message = "Il commento non può essere vuoto")
    @Size(max = 2000, message = "Il commento è troppo lungo (max 2000 caratteri)")
    private String testo;
    private LocalDateTime dataCreazione;
    // Autore
    private Long autoreId;
    private String autoreNome;
    // Issue
    private Long issueId;
    private String issueTitolo;

    public CommentoDTO() {
        // Costruttore vuoto necessario per la serializzazione/deserializzazione JSON
    }

    public static CommentoDTO fromEntity(Commento commento) {
        CommentoDTO dto = new CommentoDTO();
        dto.setIdCommento(commento.getIdCommento());
        dto.setTesto(commento.getTesto());
        dto.setDataCreazione(commento.getDataCreazione());

        mapAutore(dto, commento.getAutore());
        mapIssue(dto, commento.getIssue());

        return dto;
    }

    private static void mapAutore(CommentoDTO dto, Utente autore) {
        if (autore != null) {
            dto.setAutoreId(autore.getIdUtente());
            dto.setAutoreNome(autore.getNome() + " " + autore.getCognome());
        }
    }

    private static void mapIssue(CommentoDTO dto, Issue issue) {
        if (issue != null) {
            dto.setIssueId(issue.getIdIssue());
            dto.setIssueTitolo(issue.getTitolo());
        }
    }

    // Getter e Setter
    public Long getIdCommento() { return idCommento; }
    public void setIdCommento(Long idCommento) { this.idCommento = idCommento; }

    public String getTesto() { return testo; }
    public void setTesto(String testo) { this.testo = testo; }

    public LocalDateTime getDataCreazione() { return dataCreazione; }
    public void setDataCreazione(LocalDateTime dataCreazione) { this.dataCreazione = dataCreazione; }

    public Long getAutoreId() { return autoreId; }
    public void setAutoreId(Long autoreId) { this.autoreId = autoreId; }

    public String getAutoreNome() { return autoreNome; }
    public void setAutoreNome(String autoreNome) { this.autoreNome = autoreNome; }

    public Long getIssueId() { return issueId; }
    public void setIssueId(Long issueId) { this.issueId = issueId; }

    public String getIssueTitolo() { return issueTitolo; }
    public void setIssueTitolo(String issueTitolo) { this.issueTitolo = issueTitolo; }

}
