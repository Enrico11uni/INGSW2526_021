package bugboard.repositoryInt;

import bugboard.model.*;
import bugboard.model.Tipologia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IssueRepositoryInt extends JpaRepository<Issue, Long> {

    List<Issue> findByStato(StatoIssue stato);

    List<Issue> findByTipo(Tipologia tipologia);

    List<Issue> findByPriorita(Priorita priorita);

    List<Issue> findByReporter(Utente reporter);

    List<Issue> findByReporterAndStato(Utente reporter, StatoIssue stato);

}
