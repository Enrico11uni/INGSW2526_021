package bugboard.repositoryInt;

import bugboard.model.Utente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UtenteRepositoryInt extends JpaRepository<Utente, Long> {

    // eredita di default i metodi CRUD da JpaRepository (es. save, saveAll, findById, ecc.)

    //Optional evita il rischio di NullPointerException
    Optional<Utente> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Utente> findByEmailAndPassword(String email, String password);
}
