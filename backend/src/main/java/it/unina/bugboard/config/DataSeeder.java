package it.unina.bugboard.config;

import it.unina.bugboard.model.Utente;
import it.unina.bugboard.model.Ruolo;
import it.unina.bugboard.repository.UtenteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    // email Admin default (COSTANTI)
    private static final String DEFAULT_ADMIN_EMAIL = "admin@bugboard.com";

    @Value("${bugboard.admin.password}")
    private String adminPassword;

    private final UtenteRepository utenteRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UtenteRepository utenteRepository, PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!esisteAdmin()) {
            Utente admin = creaAdmin();
            logger.info("Admin di default creato: {}", admin.getEmail());
        } else {
            logger.info("Admin di default già presente. Nessuna azione necessaria.");
        }
    }

    // Metodi Helper
    private boolean esisteAdmin() {
        return utenteRepository.findByEmail(DEFAULT_ADMIN_EMAIL).isPresent();
    }

    private Utente creaAdmin() {
        String passwordCriptata = passwordEncoder.encode(adminPassword);

        Utente admin = new Utente(
                "Super",
                "Admin",
                DEFAULT_ADMIN_EMAIL,
                passwordCriptata,
                Ruolo.AMMINISTRATORE
        );

        return utenteRepository.save(admin);
    }

}
