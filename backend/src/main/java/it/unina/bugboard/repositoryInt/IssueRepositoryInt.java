package it.unina.bugboard.repositoryInt;

import it.unina.bugboard.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IssueRepositoryInt extends JpaRepository<Issue, Long> {

    List<Issue> findByStato(StatoIssue stato);

    List<Issue> findByTipo(Tipologia tipologia);

    List<Issue> findByPriorita(Priorita priorita);

    List<Issue> findByReporter(Utente reporter);

    boolean existsByTitoloAndReporter(String titolo, Utente reporter);

    long countByStato(StatoIssue stato);

    long countByTipo(Tipologia tipologia);

}
