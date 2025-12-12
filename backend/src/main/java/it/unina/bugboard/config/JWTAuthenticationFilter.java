package it.unina.bugboard.config;

import it.unina.bugboard.service.JWTService;
import io.micrometer.common.lang.NonNull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private final JWTService jwtService;
    private final UserDetailsService userDetailsService; // Interfaccia standard di Spring

    // Constructor Injection
    public JWTAuthenticationFilter(JWTService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 1. CONTROLLO PRELIMINARE
        // Se non c'è l'header o non inizia con "Bearer ", non è una richiesta autenticata con token.
        // Passiamo la palla al prossimo filtro (se la pagina richiede login, Spring bloccherà dopo).
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. ESTRAZIONE TOKEN
        // Tolgo "Bearer " (7 caratteri) per prendere solo la stringa del token
        jwt = authHeader.substring(7);

        // Estraggo l'email dal token usando il tuo JwtService
        // (Se il token è scaduto o invalido, qui potrebbe lanciare eccezione e bloccare tutto, che è corretto)
        userEmail = jwtService.extractUsername(jwt);

        // 3. VALIDAZIONE
        // Se ho trovato la mail E l'utente non è già autenticato nel contesto corrente
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Carico i dettagli dell'utente dal Database
            // (UserDetailsService userà la tua UtenteRepository, lo configureremo tra poco)
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            // Chiedo a JwtService: "Questo token è valido per questo utente?"
            if (jwtService.isTokenValid(jwt, userDetails.getUsername())) {

                // CREO IL PASS DI ACCESSO (Authentication Token)
                // Questo oggetto dice a Spring: "Utente verificato, ecco i suoi permessi (Authorities)"
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // REGISTRO L'UTENTE NEL CONTESTO DI SICUREZZA
                // Da ora in poi, per questa richiesta, Spring sa chi sei!
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 4. CONTINUA
        // Passo la richiesta al prossimo filtro (o al Controller)
        filterChain.doFilter(request, response);
    }
}
