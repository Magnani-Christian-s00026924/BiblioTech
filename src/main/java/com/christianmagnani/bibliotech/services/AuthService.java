package com.christianmagnani.bibliotech.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.exceptions.UnauthorizedException;
import com.christianmagnani.bibliotech.payloads.LoginDTO;
import com.christianmagnani.bibliotech.payloads.LoginResponseDTO;
import com.christianmagnani.bibliotech.repositories.UserRepository;
import com.christianmagnani.bibliotech.security.JwtTools;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTools jwtTools;
    private final UserService userService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTools jwtTools,
                       UserService userService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTools = jwtTools;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO authenticate(LoginDTO body) {

        // Lo stesso messaggio in tutti i casi di fallimento: dire "email inesistente"
        // rivelerebbe a un attaccante quali indirizzi sono registrati.
        User user = userRepository.findByEmail(body.email())
                .orElseThrow(() -> new UnauthorizedException("Credenziali non valide"));

        // matches() ri-hasha la password ricevuta con il salt estratto dall'hash salvato
        if (!passwordEncoder.matches(body.password(), user.getPassword()))
            throw new UnauthorizedException("Credenziali non valide");

        if (!user.isActive())
            throw new UnauthorizedException("Questo account è disattivato");

        return new LoginResponseDTO(jwtTools.createToken(user), userService.toDTO(user));
    }
}
