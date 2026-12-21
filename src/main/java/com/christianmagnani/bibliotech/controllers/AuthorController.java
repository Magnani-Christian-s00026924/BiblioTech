package com.christianmagnani.bibliotech.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.access.prepost.PreAuthorize;

import com.christianmagnani.bibliotech.payloads.AuthorResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewAuthorDTO;
import com.christianmagnani.bibliotech.services.AuthorService;

@RestController
@RequestMapping("/authors")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @GetMapping
    public Page<AuthorResponseDTO> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "lastName") String sortBy,
            @RequestParam(required = false) String lastName) {
        return authorService.findAll(page, size, sortBy, lastName);
    }

    @GetMapping("/{authorId}")
    public AuthorResponseDTO getById(@PathVariable UUID authorId) {
        return authorService.findByIdAsDTO(authorId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public AuthorResponseDTO create(@RequestBody @Validated NewAuthorDTO body) {
        return authorService.save(body);
    }

    @PutMapping("/{authorId}")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public AuthorResponseDTO update(@PathVariable UUID authorId,
                                    @RequestBody @Validated NewAuthorDTO body) {
        return authorService.update(authorId, body);
    }

    @DeleteMapping("/{authorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public void delete(@PathVariable UUID authorId) {
        authorService.delete(authorId);
    }

    /** Foto dell'autore. */
    @PatchMapping(value = "/{authorId}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public AuthorResponseDTO uploadPhoto(@PathVariable UUID authorId,
                                         @RequestPart("file") MultipartFile file) {
        return authorService.updatePhoto(authorId, file);
    }
}
