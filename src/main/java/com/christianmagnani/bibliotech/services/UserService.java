package com.christianmagnani.bibliotech.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.christianmagnani.bibliotech.integrations.CloudinaryService;

import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.exceptions.BadRequestException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.enums.Role;
import com.christianmagnani.bibliotech.payloads.ChangePasswordDTO;
import com.christianmagnani.bibliotech.payloads.NewUserDTO;
import com.christianmagnani.bibliotech.payloads.UpdateProfileDTO;
import com.christianmagnani.bibliotech.payloads.UserResponseDTO;
import com.christianmagnani.bibliotech.repositories.UserRepository;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryService cloudinaryService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       CloudinaryService cloudinaryService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.cloudinaryService = cloudinaryService;
    }

    // ==================== LETTURA ====================

    public User findById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException(userId));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Nessun utente con email " + email));
    }

    /**
     * Metodo richiesto da UserDetailsService: dice a Spring Security
     * dove trovare gli utenti. Il nome "username" per noi significa email.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Nessun utente con email " + email));
    }

    // ==================== REGISTRAZIONE ====================

    @Transactional
    public UserResponseDTO register(NewUserDTO body) {
        if (userRepository.existsByEmail(body.email()))
            throw new BadRequestException("L'email " + body.email() + " è già registrata");

        User user = new User(
                body.firstName(),
                body.lastName(),
                body.email(),
                passwordEncoder.encode(body.password()),   // ← mai in chiaro
                body.birthDate(),
                body.phoneNumber());

        return toDTO(userRepository.save(user));
    }

    // ==================== MAPPING ====================

    public UserResponseDTO toDTO(User user) {
        return new UserResponseDTO(
                user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
                user.getRole(), user.getAvatarUrl(), user.getBirthDate(),
                user.getPhoneNumber(), user.getRegisteredAt(), user.isActive());
    }

    // ==================== GESTIONE (staff e admin) ====================

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> findAll(int page, int size, String sortBy, Role role) {
        if (size > 50) size = 50;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return (role == null
                ? userRepository.findAll(pageable)
                : userRepository.findByRole(role, pageable)).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO findByIdAsDTO(UUID userId) {
        return toDTO(findById(userId));
    }

    /** Solo un ADMIN puo' arrivare qui: il controllo e' sull'endpoint. */
    @Transactional
    public UserResponseDTO updateRole(UUID userId, Role newRole) {
        User user = findById(userId);
        user.setRole(newRole);
        return toDTO(userRepository.save(user));
    }

    @Transactional
    public UserResponseDTO setActive(UUID userId, boolean active) {
        User user = findById(userId);
        user.setActive(active);
        return toDTO(userRepository.save(user));
    }

    // ==================== PROFILO PERSONALE ====================

    @Transactional
    public UserResponseDTO updateProfile(User current, UpdateProfileDTO body) {
        User user = findById(current.getId());
        user.setFirstName(body.firstName());
        user.setLastName(body.lastName());
        user.setBirthDate(body.birthDate());
        user.setPhoneNumber(body.phoneNumber());
        return toDTO(userRepository.save(user));
    }

    @Transactional
    public void changePassword(User current, ChangePasswordDTO body) {
        User user = findById(current.getId());

        if (!passwordEncoder.matches(body.currentPassword(), user.getPassword()))
            throw new BadRequestException("La password attuale non è corretta");

        if (passwordEncoder.matches(body.newPassword(), user.getPassword()))
            throw new BadRequestException("La nuova password deve essere diversa dalla precedente");

        user.setPassword(passwordEncoder.encode(body.newPassword()));
        userRepository.save(user);
    }

    /**
     * Requisito della consegna: immagine profilo aggiornabile DOPO la registrazione.
     * Nel database finisce solo l'URL, il file vive su Cloudinary.
     */
    @Transactional
    public UserResponseDTO updateAvatar(User current, MultipartFile file) {
        User user = findById(current.getId());
        user.setAvatarUrl(cloudinaryService.upload(file, "bibliotech/avatars"));
        return toDTO(userRepository.save(user));
    }
}
