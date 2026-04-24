package de.twinbait.schaetztool.identitaet.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.context.SecurityContextHolderFilter;

/**
 * Spring Security Konfiguration für das Schätztool.
 * <p>
 * Session-basierte Authentifizierung mit BCrypt-Passwort-Hashing.
 * Öffentliche Endpunkte: Anmeldung und Invite-Link-Zugang.
 * Geschützte Endpunkte: alle anderen API-Routen.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final SchaetztoolUserDetailsService userDetailsService;
    private final InviteTokenAuthenticationFilter inviteTokenAuthenticationFilter;

    public SecurityConfig(SchaetztoolUserDetailsService userDetailsService,
                          InviteTokenAuthenticationFilter inviteTokenAuthenticationFilter) {
        this.userDetailsService = userDetailsService;
        this.inviteTokenAuthenticationFilter = inviteTokenAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth
                        // Öffentliche Endpunkte
                        .requestMatchers("/api/auth/anmelden").permitAll()
                        .requestMatchers("/api/invite/**").permitAll()
                        // Projekt- und Schätzanforderungs-Verwaltung nur für Projektmanager
                        .requestMatchers("/api/projekte/**").hasRole("PROJEKTMANAGER")
                        .requestMatchers("/api/schaetzanforderungen/**").hasRole("PROJEKTMANAGER")
                        // Schätzdurchführungs-Endpunkte für alle authentifizierten Benutzer
                        .requestMatchers("/api/schaetzdurchfuehrungen/**").authenticated()
                        // Alle anderen API-Endpunkte erfordern Authentifizierung
                        .requestMatchers("/api/**").authenticated()
                        // Statische Ressourcen (Angular Frontend) erlauben
                        .anyRequest().permitAll())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterAfter(inviteTokenAuthenticationFilter, SecurityContextHolderFilter.class)
                .logout(logout -> logout
                        .logoutUrl("/api/auth/abmelden")
                        .logoutSuccessHandler((request, response, authentication) -> {
                            response.setStatus(HttpStatus.OK.value());
                        })
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(provider);
    }
}
