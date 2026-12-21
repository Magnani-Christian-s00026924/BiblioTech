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

import com.christianmagnani.bibliotech.enums.MediaKind;
import com.christianmagnani.bibliotech.payloads.BookLookupDTO;
import com.christianmagnani.bibliotech.payloads.BookResponseDTO;
import com.christianmagnani.bibliotech.payloads.MagazineResponseDTO;
import com.christianmagnani.bibliotech.payloads.MediaResponseDTO;
import com.christianmagnani.bibliotech.payloads.MediaSummaryDTO;
import com.christianmagnani.bibliotech.payloads.MovieResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewBookDTO;
import com.christianmagnani.bibliotech.payloads.NewMagazineDTO;
import com.christianmagnani.bibliotech.payloads.NewMovieDTO;
import com.christianmagnani.bibliotech.services.MediaService;

@RestController
@RequestMapping("/media")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    // ==================== CATALOGO (comune ai tre tipi) ====================

    /**
     * GET /media?page=0&size=10&sortBy=title
     *           &title=calvino&categoryId=...&branchId=...&onlyAvailable=true
     * Tutti i filtri sono facoltativi.
     */
    @GetMapping
    public Page<MediaSummaryDTO> search(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID branchId,
            @RequestParam(defaultValue = "false") boolean onlyAvailable,
            @RequestParam(required = false) MediaKind type) {
        return mediaService.search(page, size, sortBy, title, categoryId, branchId, onlyAvailable, type);
    }

    /** GET /media/{id} — restituisce il record del sottotipo concreto. */
    @GetMapping("/{mediaId}")
    public MediaResponseDTO getById(@PathVariable UUID mediaId) {
        return mediaService.findByIdAsDTO(mediaId);
    }

    /** DELETE /media/{id} — uguale per tutti i sottotipi. */
    @DeleteMapping("/{mediaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public void delete(@PathVariable UUID mediaId) {
        mediaService.delete(mediaId);
    }

    /** Copertina del media. */
    @PatchMapping(value = "/{mediaId}/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public MediaResponseDTO uploadCover(@PathVariable UUID mediaId,
                                        @RequestPart("file") MultipartFile file) {
        return mediaService.updateCover(mediaId, file);
    }

    // ==================== LIBRI ====================

    /** Anteprima dei dati da Google Books: non salva niente. */
    @GetMapping("/books/lookup")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public BookLookupDTO lookupByIsbn(@RequestParam String isbn) {
        return mediaService.lookupByIsbn(isbn);
    }

    /** Crea il libro dal solo ISBN: titolo, autori, copertina e descrizione da Google Books. */
    @PostMapping("/books/from-isbn")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public BookResponseDTO createFromIsbn(@RequestParam String isbn,
                                          @RequestParam UUID categoryId,
                                          @RequestParam UUID branchId,
                                          @RequestParam(defaultValue = "1") int totalCopies) {
        return mediaService.createFromIsbn(isbn, categoryId, branchId, totalCopies);
    }

    @PostMapping("/books")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public BookResponseDTO createBook(@RequestBody @Validated NewBookDTO body) {
        return mediaService.saveBook(body);
    }

    @PutMapping("/books/{mediaId}")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public BookResponseDTO updateBook(@PathVariable UUID mediaId,
                                      @RequestBody @Validated NewBookDTO body) {
        return mediaService.updateBook(mediaId, body);
    }

    // ==================== FILM ====================

    @PostMapping("/movies")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public MovieResponseDTO createMovie(@RequestBody @Validated NewMovieDTO body) {
        return mediaService.saveMovie(body);
    }

    @PutMapping("/movies/{mediaId}")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public MovieResponseDTO updateMovie(@PathVariable UUID mediaId,
                                        @RequestBody @Validated NewMovieDTO body) {
        return mediaService.updateMovie(mediaId, body);
    }

    // ==================== RIVISTE ====================

    @PostMapping("/magazines")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public MagazineResponseDTO createMagazine(@RequestBody @Validated NewMagazineDTO body) {
        return mediaService.saveMagazine(body);
    }

    @PutMapping("/magazines/{mediaId}")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public MagazineResponseDTO updateMagazine(@PathVariable UUID mediaId,
                                              @RequestBody @Validated NewMagazineDTO body) {
        return mediaService.updateMagazine(mediaId, body);
    }
}
