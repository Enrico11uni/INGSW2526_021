package it.unina.bugboard.repository;

import it.unina.bugboard.model.Utente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UtenteRepository extends JpaRepository<Utente, Long> {

    // eredita di default i metodi CRUD da JpaRepository (es. save, saveAll, findById, ecc.)

    //Optional evita il rischio di NullPointerException
    Optional<Utente> findByEmail(String email);
    boolean existsByEmail(String email);

}
