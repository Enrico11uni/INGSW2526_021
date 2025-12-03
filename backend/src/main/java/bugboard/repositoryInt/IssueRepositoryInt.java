package bugboard.repositoryInt;

import bugboard.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IssueRepositoryInt extends JpaRepository<Issue, Long> {

    List<Issue> findByStato(StatoIssue stato);

    List<Issue> findByTipo(Tipologia tipologia);

    List<Issue> findByPriorita(Priorita priorita);

    List<Issue> findByReporter(Utente reporter);

    // Teoricamente non dovrebbe servire, avendo già le due precedenti
    //List<Issue> findByReporterAndStato(Utente reporter, StatoIssue stato);

    boolean existsByTitoloAndReporter(String titolo, Utente reporter);



}
