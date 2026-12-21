package com.christianmagnani.bibliotech.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
// Senza questa, le @PreAuthorize vengono ignorate IN SILENZIO: la sicurezza
// a livello di metodo e' disattivata di default.
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // I default di Spring Security non servono in una REST API stateless con JWT:
        http.formLogin(AbstractHttpConfigurer::disable);   // niente form HTML di login
        http.httpBasic(AbstractHttpConfigurer::disable);   // niente credenziali a ogni richiesta
        http.csrf(AbstractHttpConfigurer::disable);        // il CSRF protegge i form del browser
        http.sessionManagement(session ->                  // nessuna sessione lato server:
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // Senza questa riga il bean CorsConfigurationSource verrebbe ignorato
        // e le richieste cross-origin sarebbero bloccate comunque.
        http.cors(Customizer.withDefaults());

        // Spring non blocca niente: e' il nostro JwtFilter a decidere chi passa,
        // e poi le @PreAuthorize sui singoli metodi a decidere cosa puo' fare.
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        // il nostro filtro va PRIMA di quello standard di Spring Security
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
