package com.christianmagnani.bibliotech.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.christianmagnani.bibliotech.integrations.CloudinaryService;

import com.christianmagnani.bibliotech.entities.Author;
import com.christianmagnani.bibliotech.exceptions.BadRequestException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.payloads.AuthorResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewAuthorDTO;
import com.christianmagnani.bibliotech.repositories.AuthorRepository;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final CloudinaryService cloudinaryService;

    public AuthorService(AuthorRepository authorRepository, CloudinaryService cloudinaryService) {
        this.authorRepository = authorRepository;
        this.cloudinaryService = cloudinaryService;
    }

    // se lastName è assente restituisce tutti, altrimenti filtra
    public Page<AuthorResponseDTO> findAll(int page, int size, String sortBy, String lastName) {
        if (size > 50) size = 50;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));

        Page<Author> result = (lastName == null || lastName.isBlank())
                ? authorRepository.findAll(pageable)
                : authorRepository.findByLastNameContainingIgnoreCase(lastName, pageable);

        return result.map(this::toDTO);
    }

    // per uso interno degli altri service
    public Author findById(UUID authorId) {
        return authorRepository.findById(authorId)
                .orElseThrow(() -> new NotFoundException(authorId));
    }

    public AuthorResponseDTO findByIdAsDTO(UUID authorId) {
        return toDTO(findById(authorId));
    }

    public AuthorResponseDTO save(NewAuthorDTO body) {
        validateDates(body);
        checkDuplicate(body, null);

        Author created = new Author(body.firstName(), body.lastName(),
                body.biography(), body.birthDate(), body.nationality());
        created.setDeathDate(body.deathDate());
        return toDTO(authorRepository.save(created));
    }

    public AuthorResponseDTO update(UUID authorId, NewAuthorDTO body) {
        validateDates(body);
        Author found = findById(authorId);
        checkDuplicate(body, found.getId());

        found.setFirstName(body.firstName());
        found.setLastName(body.lastName());
        found.setBiography(body.biography());
        found.setBirthDate(body.birthDate());
        found.setDeathDate(body.deathDate());
        found.setNationality(body.nationality());
        return toDTO(authorRepository.save(found));
    }

    public void delete(UUID authorId) {
        authorRepository.delete(findById(authorId));
    }

    // ---------- regole di business ----------

    private void validateDates(NewAuthorDTO body) {
        if (body.birthDate() != null && body.deathDate() != null
                && !body.deathDate().isAfter(body.birthDate()))
            throw new BadRequestException(
                    "La data di morte deve essere successiva a quella di nascita");
    }

    // currentId null in creazione; in modifica esclude sé stesso dal controllo
    private void checkDuplicate(NewAuthorDTO body, UUID currentId) {
        authorRepository
                .findByFirstNameIgnoreCaseAndLastNameIgnoreCase(body.firstName(), body.lastName())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new BadRequestException("Esiste già un autore chiamato "
                            + body.firstName() + " " + body.lastName());
                });
    }

    // ---------- mapping ----------

    private AuthorResponseDTO toDTO(Author author) {
        return new AuthorResponseDTO(author.getId(), author.getFirstName(),
                author.getLastName(), author.getBiography(), author.getBirthDate(),
                author.getDeathDate(), author.getNationality(), author.getPhotoUrl());
    }

    /**
     * Cerca un autore per nome completo e lo crea se non esiste.
     * Serve all'import da Google Books, che restituisce solo stringhe tipo "Italo Calvino".
     * Lo split sull'ultimo spazio e' un'approssimazione: "Gabriel Garcia Marquez" diventa
     * nome="Gabriel Garcia", cognome="Marquez". Per i cognomi composti e' imperfetto,
     * ma e' l'unico dato che l'API fornisce.
     */
    @Transactional
    public Author findOrCreateByFullName(String fullName) {
        String pulito = fullName == null ? "" : fullName.trim().replaceAll("\\s+", " ");
        if (pulito.isEmpty())
            throw new BadRequestException("Nome autore vuoto");

        int ultimoSpazio = pulito.lastIndexOf(' ');
        String firstName = ultimoSpazio > 0 ? pulito.substring(0, ultimoSpazio) : pulito;
        String lastName  = ultimoSpazio > 0 ? pulito.substring(ultimoSpazio + 1) : pulito;

        return authorRepository
                .findByFirstNameIgnoreCaseAndLastNameIgnoreCase(firstName, lastName)
                .orElseGet(() -> authorRepository.save(
                        new Author(firstName, lastName, null, null, null)));
    }

    @Transactional
    public AuthorResponseDTO updatePhoto(UUID authorId, MultipartFile file) {
        Author author = findById(authorId);
        author.setPhotoUrl(cloudinaryService.upload(file, "bibliotech/authors"));
        return toDTO(authorRepository.save(author));
    }
}
