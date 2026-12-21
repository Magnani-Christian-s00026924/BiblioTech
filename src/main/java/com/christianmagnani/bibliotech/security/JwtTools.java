package com.christianmagnani.bibliotech.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.exceptions.UnauthorizedException;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtTools {

    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtTools(@Value("${jwt.secret}") String secret,
                    @Value("${jwt.expiration-ms}") long expirationMs) {
        // HMAC-SHA256 richiede una chiave di almeno 32 byte
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /** Costruisce e firma il token per un utente appena autenticato. */
    public String createToken(User user) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))   // chi e': lo useremo per ricaricarlo
                .claim("email", user.getEmail())         // claim comodi per il client,
                .claim("role", user.getRole().name())    // non sono la fonte di verita'
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(secretKey)
                .compact();
    }

    /**
     * Verifica firma e scadenza. Il parser di JJWT fa tutti i controlli da solo:
     * a noi basta catturare l'eccezione e tradurla in un 401.
     */
    public void verifyToken(String token) {
        try {
            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
        } catch (Exception ex) {
            throw new UnauthorizedException("Token non valido o scaduto: effettua di nuovo il login");
        }
    }

    /** Estrae il subject, cioe' l'id dell'utente. */
    public String extractIdFromToken(String token) {
        try {
            return Jwts.parser().verifyWith(secretKey).build()
                    .parseSignedClaims(token).getPayload().getSubject();
        } catch (Exception ex) {
            throw new UnauthorizedException("Token non valido o scaduto: effettua di nuovo il login");
        }
    }
}
