package it.unina.bugboard.service;

import it.unina.bugboard.dto.UtenteDTO;
import it.unina.bugboard.exception.*;
import it.unina.bugboard.model.*;
import it.unina.bugboard.repository.UtenteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UtenteServiceTest {

    @Mock UtenteRepository utenteRepo;
    @Mock PasswordEncoder encoder;
    @InjectMocks UtenteService service;

    // ----- Test casi validi - 1 -----

    // TC1: Creazione Utenza con successo (CE1, CE4)
    @Test
    void testCreaUtenza_TC1_Successo() {
        // Arrange
        Utente admin = new Utente("Admin", "User", "admin@test.com", "P4ssw0rd!", Ruolo.AMMINISTRATORE);
        ReflectionTestUtils.setField(admin, "idUtente", 1L);

        // DTO valido (Ruolo USER o ADMIN è ininfluente per la validità, basta che i dati siano corretti)
        UtenteDTO dto = new UtenteDTO(null, "Mario", "Rossi", "user@test.com", "P4ssw0rd!", Ruolo.USER);

        when(utenteRepo.findById(1L)).thenReturn(Optional.of(admin));
        when(utenteRepo.existsByEmail(dto.getEmail())).thenReturn(false);
        when(encoder.encode(anyString())).thenReturn("hashedPwd");
        when(utenteRepo.save(any(Utente.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        UtenteDTO result = service.creaNuovaUtenza(dto, 1L);

        // Assert
        assertNotNull(result);
        assertEquals("user@test.com", result.getEmail());
    }

    // ----- Test casi non validi - 4 -----

    // TC2: Richiedente ha ruolo USER (CE2, CE4 - Utente Non autorizzato)
    @Test
    void testCreaUtenza_TC2_RichiedenteNonAutorizzato() {
        // Arrange
        Utente simpleUser = new Utente("Simple", "User", "user@test.com", "P4ssw0rd!", Ruolo.USER);
        ReflectionTestUtils.setField(simpleUser, "idUtente", 2L);
        UtenteDTO dto = new UtenteDTO(null, "Mario", "Rossi", "new@test.com", "P4ssw0rd!", Ruolo.USER);

        when(utenteRepo.findById(2L)).thenReturn(Optional.of(simpleUser));

        // Act & Assert
        assertThrows(PermissionDeniedException.class, () -> service.creaNuovaUtenza(dto, 2L));
        verify(utenteRepo, never()).save(any());
    }

    // TC3: Richiedente non trovato o ID negativo (CE3, CE4 - Resource Not Found)
    @Test
    void testCreaUtenza_TC3_RichiedenteNonTrovato() {
        // Arrange
        Long idGhost = -5L; // Testiamo ID negativo per completezza
        UtenteDTO dto = new UtenteDTO(null, "Mario", "Rossi", "new@test.com", "P4ssw0rd!", Ruolo.USER);

        when(utenteRepo.findById(idGhost)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> service.creaNuovaUtenza(dto, idGhost));
        verify(utenteRepo, never()).save(any());
    }

    // TC4: Password Debole (CE1, CE5 - Invalid Input)
    @Test
    void testCreaUtenza_TC4_PasswordDebole() {
        // Arrange
        Utente admin = new Utente("Admin", "User", "admin@test.com", "P4ssw0rd!", Ruolo.AMMINISTRATORE);
        ReflectionTestUtils.setField(admin, "idUtente", 1L);
        // Password "weak" non rispetta la regex
        UtenteDTO dto = new UtenteDTO(null, "Mario", "Rossi", "new@test.com", "weak", Ruolo.USER);

        when(utenteRepo.findById(1L)).thenReturn(Optional.of(admin));

        // Act & Assert
        assertThrows(InvalidInputException.class, () -> service.creaNuovaUtenza(dto, 1L));
        verify(utenteRepo, never()).save(any());
    }

    // TC5: Email Duplicata (CE1, CE6 - Resource Already Exists)
    @Test
    void testCreaUtenza_TC5_EmailDuplicata() {
        // Arrange
        Utente admin = new Utente("Admin", "User", "admin@test.com", "P4ssw0rd!", Ruolo.AMMINISTRATORE);
        ReflectionTestUtils.setField(admin, "idUtente", 1L);
        UtenteDTO dto = new UtenteDTO(null, "Mario", "Rossi", "esiste@test.com", "P4ssw0rd!", Ruolo.USER);

        when(utenteRepo.findById(1L)).thenReturn(Optional.of(admin));
        when(utenteRepo.existsByEmail(dto.getEmail())).thenReturn(true);

        // Act & Assert
        assertThrows(ResourceAlreadyExistsException.class, () -> service.creaNuovaUtenza(dto, 1L));
        verify(utenteRepo, never()).save(any());
    }
}