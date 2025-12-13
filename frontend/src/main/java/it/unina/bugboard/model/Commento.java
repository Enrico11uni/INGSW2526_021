package it.unina.bugboard.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Commento {

    private Long idCommento;
    private String testo;
    private LocalDateTime dataCreazione;
    private Long autoreId;
    private String autoreNome;
    private Long issueId;
    private String issueTitolo;

    public Commento() {}

    public Commento(String testo, Long issueId) {
        this.testo = testo;
        this.issueId = issueId;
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
