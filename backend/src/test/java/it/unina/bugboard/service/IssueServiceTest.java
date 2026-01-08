package it.unina.bugboard.service;

import it.unina.bugboard.dto.IssueDTO;
import it.unina.bugboard.exception.ResourceAlreadyExistsException;
import it.unina.bugboard.exception.ResourceNotFoundException;
import it.unina.bugboard.model.*;
import it.unina.bugboard.repository.IssueRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IssueServiceTest {

    @Mock IssueRepository issueRepo;
    @Mock UtenteService utenteService;
    @InjectMocks IssueService service;

    // ----- Test casi validi - 1 -----

    // TC1: Creazione Issue con successo (CE1, CE3)
    @Test
    void testCreaIssue_TC1_Successo() {
        // Arrange
        String email = "dev@test.com";
        Utente reporter = new Utente("Dev", "Eloper", email, "P4ssw0rd!", Ruolo.USER);
        ReflectionTestUtils.setField(reporter, "idUtente", 10L); // forziamo l'id del reporter a 10

        IssueDTO dto = new IssueDTO();
        dto.setTitolo("Bug Login");

        when(utenteService.getIdByEmail(email)).thenReturn(10L);
        when(utenteService.getEntityById(10L)).thenReturn(reporter);
        when(issueRepo.existsByTitoloAndReporter(dto.getTitolo(), reporter)).thenReturn(false);
        when(issueRepo.save(any(Issue.class))).thenAnswer(invocation -> {
            Issue saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "idIssue", 100L); // Assegnazione ID fittizio
            return saved;
        });

        // Act
        IssueDTO res = service.creaNuovaIssue(dto, email);

        // Assert
        assertNotNull(res, "Il risultato non deve essere null");
        assertEquals("Bug Login", res.getTitolo());
        assertEquals(100L, res.getIdIssue(), "L'ID della issue salvata deve essere 100");

        verify(issueRepo, times(1)).save(any(Issue.class));
    }

    // ----- Test casi non validi - 2 -----

    // TC2: Reporter non trovato (CE1, CE4 - Resource Not Found)
    @Test
    void testCreaIssue_TC2_ReporterNonTrovato() {
        // Arrange
        String email = "ghost@test.com"; // Email che non esiste
        IssueDTO dto = new IssueDTO();
        dto.setTitolo("QualsiasiTitoloNonPresente");

        when(utenteService.getIdByEmail(email)).thenThrow(new ResourceNotFoundException("Utente non trovato"));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.creaNuovaIssue(dto, email);
        });

        verify(issueRepo, never()).save(any());
    }

    // TC3: Issue Duplicata (CE2, CE3 - Resource Already Exists)
    @Test
    void testCreaIssue_TC3_IssueDuplicata() {
        // Arrange
        String email = "dev@test.com";
        Utente reporter = new Utente("Dev", "Eloper", email, "P4ssw0rd!", Ruolo.USER);
        ReflectionTestUtils.setField(reporter, "idUtente", 10L);

        IssueDTO dto = new IssueDTO();
        dto.setTitolo("Bug Già Presente"); // Titolo già usato

        when(utenteService.getIdByEmail(email)).thenReturn(10L);
        when(utenteService.getEntityById(10L)).thenReturn(reporter);

        when(issueRepo.existsByTitoloAndReporter(dto.getTitolo(), reporter)).thenReturn(true);

        // Act & Assert
        assertThrows(ResourceAlreadyExistsException.class, () -> {
            service.creaNuovaIssue(dto, email);
        });

        verify(issueRepo, never()).save(any());
    }
}