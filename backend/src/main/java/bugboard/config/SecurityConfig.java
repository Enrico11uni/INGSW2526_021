package bugboard.config;

import bugboard.repositoryInt.UtenteRepositoryInt;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JWTAuthenticationFilter jwtAuthFilter;
    private final UtenteRepositoryInt utenteRepository; // La tua repository

    // Constructor Injection
    public SecurityConfig(JWTAuthenticationFilter jwtAuthFilter, UtenteRepositoryInt utenteRepository) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.utenteRepository = utenteRepository;
    }

    // --- 1. CONFIGURAZIONE UTENTI (UserDetailsService) ---
    // Spieghiamo a Spring come trovare gli utenti nel nostro DB
    @Bean
    public UserDetailsService userDetailsService() {
        return email -> utenteRepository.findByEmail(email)
                .map(utente -> org.springframework.security.core.userdetails.User.builder()
                        .username(utente.getEmail())
                        .password(utente.getPassword())
                        .roles(utente.getRuolo().name()) // Mappa il tuo Enum Ruolo in un Ruolo Spring
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato con email: " + email));
    }

    // --- 2. CONFIGURAZIONE AUTENTICAZIONE ---
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService()); // Usa il metodo sopra
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Disabilita CSRF (necessario per le chiamate POST da Postman/JavaFX)
                .authorizeHttpRequests(auth -> auth // Permetti a TUTTI di chiamare le API (per ora)
                        // LE PAGINE PUBBLICHE (Login, Registrazione)
                        // Attenzione: assicurati che il Controller Auth risponda a /api/auth/...
                        .requestMatchers("/api/auth/**").permitAll()
                        .anyRequest().authenticated()
                )
                // Disabilita la sessione (Cookie) -> Usiamo solo TOKEN
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())

                // AGGIUNGI IL TUO FILTRO JWT PRIMA DI QUELLO STANDARD
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
