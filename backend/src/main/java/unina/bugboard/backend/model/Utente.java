package unina.bugboard.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity // <-- Questa annotazione dice: "Trasformami in una tabella SQL"
public class Utente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String email;
    private String password;

    // Getter e Setter (o usa Lombok @Data se l'hai aggiunto)
}