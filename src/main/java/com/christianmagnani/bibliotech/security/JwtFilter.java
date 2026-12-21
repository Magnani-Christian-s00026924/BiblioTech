package com.christianmagnani.bibliotech.security;

import java.io.IOException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.exceptions.UnauthorizedException;
import com.christianmagnani.bibliotech.services.UserService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Intercetta ogni richiesta prima che arrivi al controller: estrae il token
 * dall'header Authorization, lo verifica e popola il SecurityContext.
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    /** Endpoint raggiungibili senza token: senza questi non potresti nemmeno fare il login. */
    private static final String[] ROTTE_PUBBLICHE = { "/auth/**" };

    private final JwtTools jwtTools;
    private final UserService userService;
    private final HandlerExceptionResolver exceptionResolver;
    private final AntPathMatcher matcher = new AntPathMatcher();

    public JwtFilter(JwtTools jwtTools,
                     UserService userService,
                     // il resolver di Spring MVC: serve a far passare le eccezioni
                     // del filtro dal nostro @RestControllerAdvice
                     @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
        this.jwtTools = jwtTools;
        this.userService = userService;
        this.exceptionResolver = exceptionResolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // 1. l'header deve esserci ed essere nel formato "Bearer <token>"
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer "))
                throw new UnauthorizedException(
                        "Token mancante: inserisci l'header Authorization: Bearer <token>");

            // 2. via il prefisso "Bearer " (7 caratteri)
            String token = authHeader.substring(7);

            // 3. firma e scadenza
            jwtTools.verifyToken(token);

            // 4. l'utente si ricarica dal database, non si crede al token
            String userId = jwtTools.extractIdFromToken(token);
            User currentUser = userService.findById(UUID.fromString(userId));

            if (!currentUser.isActive())
                throw new UnauthorizedException("Questo account è stato disattivato");

            // 5. si costruisce l'Authentication e si mette nel SecurityContext
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    currentUser, null, currentUser.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 6. via libera al resto della catena
            filterChain.doFilter(request, response);

        } catch (Exception ex) {
            // Le eccezioni lanciate in un filtro NON arrivano al @RestControllerAdvice,
            // perche' i filtri girano prima del DispatcherServlet. Il resolver le
            // reinstrada li', cosi' la risposta d'errore ha lo stesso formato di tutte.
            SecurityContextHolder.clearContext();
            exceptionResolver.resolveException(request, response, null, ex);
        }
    }

    /** true = il filtro non viene applicato a questa richiesta. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Il preflight CORS e' una OPTIONS senza header Authorization:
        // se il filtro la bloccasse, il browser non invierebbe mai la richiesta vera.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;

        String path = request.getRequestURI();
        for (String rotta : ROTTE_PUBBLICHE)
            if (matcher.match(rotta, path)) return true;
        return false;
    }
}
