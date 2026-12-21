package com.christianmagnani.bibliotech.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.enums.Role;
import com.christianmagnani.bibliotech.payloads.ChangePasswordDTO;
import com.christianmagnani.bibliotech.payloads.UpdateProfileDTO;
import com.christianmagnani.bibliotech.payloads.UserResponseDTO;
import com.christianmagnani.bibliotech.services.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ==================== IL PROPRIO PROFILO ====================

    /** @AuthenticationPrincipal inietta l'utente che il JwtFilter ha messo nel contesto. */
    @GetMapping("/me")
    public UserResponseDTO getProfile(@AuthenticationPrincipal User currentUser) {
        return userService.toDTO(currentUser);
    }

    @PutMapping("/me")
    public UserResponseDTO updateProfile(@AuthenticationPrincipal User currentUser,
                                         @RequestBody @Validated UpdateProfileDTO body) {
        return userService.updateProfile(currentUser, body);
    }

    @PatchMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal User currentUser,
                               @RequestBody @Validated ChangePasswordDTO body) {
        userService.changePassword(currentUser, body);
    }

    /**
     * Immagine profilo. consumes = multipart/form-data perche' qui non viaggia
     * JSON ma un file binario: le slide lo spiegano nel capitolo su Cloudinary.
     */
    @PatchMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserResponseDTO uploadAvatar(@AuthenticationPrincipal User currentUser,
                                        @RequestPart("file") MultipartFile file) {
        return userService.updateAvatar(currentUser, file);
    }

    // ==================== GESTIONE UTENTI ====================

    @GetMapping
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public Page<UserResponseDTO> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "lastName") String sortBy,
            @RequestParam(required = false) Role role) {
        return userService.findAll(page, size, sortBy, role);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public UserResponseDTO getById(@PathVariable UUID userId) {
        return userService.findByIdAsDTO(userId);
    }

    /** Promuovere o declassare un utente e' privilegio del solo ADMIN. */
    @PatchMapping("/{userId}/role")
    @PreAuthorize("hasAuthority('ADMIN')")
    public UserResponseDTO updateRole(@PathVariable UUID userId, @RequestParam Role role) {
        return userService.updateRole(userId, role);
    }

    @PatchMapping("/{userId}/active")
    @PreAuthorize("hasAuthority('ADMIN')")
    public UserResponseDTO setActive(@PathVariable UUID userId, @RequestParam boolean active) {
        return userService.setActive(userId, active);
    }
}
