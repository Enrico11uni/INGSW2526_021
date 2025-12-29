package it.unina.bugboard.repository;

import it.unina.bugboard.model.Commento;
import it.unina.bugboard.model.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentoRepository extends JpaRepository<Commento, Long> {

    List<Commento> findByIssueOrderByDataCreazioneAsc(Issue issue);

}
