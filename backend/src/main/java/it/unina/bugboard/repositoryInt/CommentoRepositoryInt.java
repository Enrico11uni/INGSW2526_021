package it.unina.bugboard.repositoryInt;

import it.unina.bugboard.model.Commento;
import it.unina.bugboard.model.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentoRepositoryInt extends JpaRepository<Commento, Long> {

    List<Commento> findByIssueOrderByDataCreazioneAsc(Issue issue);

}
