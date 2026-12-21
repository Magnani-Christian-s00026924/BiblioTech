package com.christianmagnani.bibliotech.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.christianmagnani.bibliotech.payloads.LoginDTO;
import com.christianmagnani.bibliotech.payloads.LoginResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewUserDTO;
import com.christianmagnani.bibliotech.payloads.UserResponseDTO;
import com.christianmagnani.bibliotech.services.AuthService;
import com.christianmagnani.bibliotech.services.UserService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO register(@RequestBody @Validated NewUserDTO body) {
        return userService.register(body);
    }

    @PostMapping("/login")
    public LoginResponseDTO login(@RequestBody @Validated LoginDTO body) {
        return authService.authenticate(body);
    }
}
