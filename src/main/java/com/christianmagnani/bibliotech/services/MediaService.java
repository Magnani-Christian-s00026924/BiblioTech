package com.christianmagnani.bibliotech.services;

import java.time.Year;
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
import com.christianmagnani.bibliotech.entities.Book;
import com.christianmagnani.bibliotech.entities.MediaContribution;
import com.christianmagnani.bibliotech.entities.Branch;
import com.christianmagnani.bibliotech.entities.Category;
import com.christianmagnani.bibliotech.entities.Magazine;
import com.christianmagnani.bibliotech.entities.Media;
import com.christianmagnani.bibliotech.entities.Movie;
import com.christianmagnani.bibliotech.exceptions.BadRequestException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.enums.ContributionRole;
import com.christianmagnani.bibliotech.enums.MediaKind;
import com.christianmagnani.bibliotech.integrations.BookLookupService;
import com.christianmagnani.bibliotech.payloads.BookLookupDTO;
import com.christianmagnani.bibliotech.payloads.BookResponseDTO;
import com.christianmagnani.bibliotech.payloads.BranchSummaryDTO;
import com.christianmagnani.bibliotech.payloads.CategoryResponseDTO;
import com.christianmagnani.bibliotech.payloads.MagazineResponseDTO;
import com.christianmagnani.bibliotech.payloads.MediaResponseDTO;
import com.christianmagnani.bibliotech.payloads.MediaSummaryDTO;
import com.christianmagnani.bibliotech.payloads.MovieResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewBookDTO;
import com.christianmagnani.bibliotech.payloads.NewMagazineDTO;
import com.christianmagnani.bibliotech.payloads.NewMediaDTO;
import com.christianmagnani.bibliotech.payloads.NewMovieDTO;
import com.christianmagnani.bibliotech.repositories.BookRepository;
import com.christianmagnani.bibliotech.repositories.MediaContributionRepository;
import com.christianmagnani.bibliotech.repositories.MediaRepository;

@Service
public class MediaService {

    private final MediaRepository mediaRepository;
    private final BookRepository bookRepository;
    private final CategoryService categoryService;
    private final BranchService branchService;
    private final AuthorService authorService;
    private final MediaContributionRepository contributionRepository;
    private final BookLookupService bookLookupService;
    private final CloudinaryService cloudinaryService;

    public MediaService(MediaRepository mediaRepository,
                        BookRepository bookRepository,
                        CategoryService categoryService,
                        BranchService branchService,
                        AuthorService authorService,
                        MediaContributionRepository contributionRepository,
                        BookLookupService bookLookupService,
                        CloudinaryService cloudinaryService) {
        this.cloudinaryService = cloudinaryService;
        this.mediaRepository = mediaRepository;
        this.bookRepository = bookRepository;
        this.categoryService = categoryService;
        this.branchService = branchService;
        this.authorService = authorService;
        this.contributionRepository = contributionRepository;
        this.bookLookupService = bookLookupService;
    }

    // ==================== LETTURA ====================

    /** Catalogo: tutti i filtri sono facoltativi, null li disattiva. */
    @Transactional(readOnly = true)
    public Page<MediaSummaryDTO> search(int page, int size, String sortBy, String title, UUID categoryId, UUID branchId, boolean onlyAvailable, MediaKind type) {
        if (size > 50) size = 50;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));

        // stringa vuota invece di null: PostgreSQL non sa applicare LOWER() a un null non tipizzato
        String cleanTitle = (title == null) ? "" : title.trim();

        return mediaRepository
                .search(cleanTitle, categoryId, branchId, onlyAvailable, classeDi(type), pageable)
                .map(this::toSummaryDTO);
    }

    // TYPE(m) in JPQL confronta la classe concreta: serve il Class, non l'enum
    private Class<? extends Media> classeDi(MediaKind type) {
        if (type == null) return null;
        return switch (type) {
            case BOOK -> Book.class;
            case MOVIE -> Movie.class;
            case MAGAZINE -> Magazine.class;
        };
    }

    /** Per uso interno degli altri service: restituisce l'entita'. */
    public Media findById(UUID mediaId) {
        return mediaRepository.findById(mediaId)
                .orElseThrow(() -> new NotFoundException(mediaId));
    }

    @Transactional(readOnly = true)
    public MediaResponseDTO findByIdAsDTO(UUID mediaId) {
        Media media = mediaRepository.findByIdWithRelations(mediaId)
                .orElseThrow(() -> new NotFoundException(mediaId));
        return toDetailDTO(media);
    }

    // ==================== CREAZIONE ====================

    @Transactional
    public BookResponseDTO saveBook(NewBookDTO body) {
        validateCommon(body);
        if (bookRepository.existsByIsbn(body.isbn()))
            throw new BadRequestException("Esiste già un libro con ISBN " + body.isbn());

        Book book = new Book();
        applyCommonFields(book, body);
        book.setIsbn(body.isbn());
        book.setPageCount(body.pageCount());
        book.setPublisher(body.publisher());

        return (BookResponseDTO) toDetailDTO(mediaRepository.save(book));
    }

    @Transactional
    public MovieResponseDTO saveMovie(NewMovieDTO body) {
        validateCommon(body);

        Movie movie = new Movie();
        applyCommonFields(movie, body);
        movie.setDurationMinutes(body.durationMinutes());
        movie.setFormat(body.format());
        movie.setMinimumAge(body.minimumAge());

        return (MovieResponseDTO) toDetailDTO(mediaRepository.save(movie));
    }

    @Transactional
    public MagazineResponseDTO saveMagazine(NewMagazineDTO body) {
        validateCommon(body);

        Magazine magazine = new Magazine();
        applyCommonFields(magazine, body);
        magazine.setIssn(body.issn());
        magazine.setIssueNumber(body.issueNumber());
        magazine.setPeriodicity(body.periodicity());

        return (MagazineResponseDTO) toDetailDTO(mediaRepository.save(magazine));
    }

    // ==================== IMPORT DA GOOGLE BOOKS ====================

    /** Anteprima: interroga Google Books e basta, non salva niente. */
    public BookLookupDTO lookupByIsbn(String isbn) {
        return bookLookupService.findByIsbn(isbn);
    }

    /**
     * Crea un libro a partire dal solo ISBN: i dati bibliografici arrivano da
     * Google Books, e gli autori diventano entita' Author collegate da
     * MediaContribution. Il bibliotecario indica solo categoria, sede e copie.
     */
    @Transactional
    public BookResponseDTO createFromIsbn(String isbn, UUID categoryId,
                                          UUID branchId, int totalCopies) {
        BookLookupDTO dati = bookLookupService.findByIsbn(isbn);

        if (bookRepository.existsByIsbn(dati.isbn()))
            throw new BadRequestException("Esiste già un libro con ISBN " + dati.isbn());

        Book book = new Book();
        applyCommonFields(book, new NewBookDTO(
                dati.title(), dati.publicationYear(), dati.description(), dati.language(),
                totalCopies, categoryId, branchId,
                dati.isbn(), dati.pageCount(), dati.publisher()));
        book.setIsbn(dati.isbn());
        book.setPageCount(dati.pageCount());
        book.setPublisher(dati.publisher());
        book.setCoverUrl(dati.coverUrl());

        Book salvato = mediaRepository.save(book);

        // gli autori di Google diventano entita' del nostro dominio
        int ordine = 1;
        for (String nome : dati.authors()) {
            Author autore = authorService.findOrCreateByFullName(nome);
            if (!contributionRepository.existsByMedia_IdAndAuthor_IdAndRole(
                    salvato.getId(), autore.getId(), ContributionRole.AUTHOR))
                contributionRepository.save(new MediaContribution(
                        salvato, autore, ContributionRole.AUTHOR, ordine++));
        }

        return (BookResponseDTO) toDetailDTO(salvato);
    }

    /** Copertina del media: il file va su Cloudinary, nel database solo l'URL. */
    @Transactional
    public MediaResponseDTO updateCover(UUID mediaId, MultipartFile file) {
        Media media = findById(mediaId);
        media.setCoverUrl(cloudinaryService.upload(file, "bibliotech/covers"));
        mediaRepository.save(media);
        return findByIdAsDTO(mediaId);
    }

    // ==================== MODIFICA ====================

    @Transactional
    public BookResponseDTO updateBook(UUID mediaId, NewBookDTO body) {
        validateCommon(body);
        Book book = requireType(findById(mediaId), Book.class);

        if (!book.getIsbn().equals(body.isbn()) && bookRepository.existsByIsbn(body.isbn()))
            throw new BadRequestException("Esiste già un libro con ISBN " + body.isbn());

        applyCommonFields(book, body);
        book.setIsbn(body.isbn());
        book.setPageCount(body.pageCount());
        book.setPublisher(body.publisher());

        return (BookResponseDTO) toDetailDTO(mediaRepository.save(book));
    }

    @Transactional
    public MovieResponseDTO updateMovie(UUID mediaId, NewMovieDTO body) {
        validateCommon(body);
        Movie movie = requireType(findById(mediaId), Movie.class);

        applyCommonFields(movie, body);
        movie.setDurationMinutes(body.durationMinutes());
        movie.setFormat(body.format());
        movie.setMinimumAge(body.minimumAge());

        return (MovieResponseDTO) toDetailDTO(mediaRepository.save(movie));
    }

    @Transactional
    public MagazineResponseDTO updateMagazine(UUID mediaId, NewMagazineDTO body) {
        validateCommon(body);
        Magazine magazine = requireType(findById(mediaId), Magazine.class);

        applyCommonFields(magazine, body);
        magazine.setIssn(body.issn());
        magazine.setIssueNumber(body.issueNumber());
        magazine.setPeriodicity(body.periodicity());

        return (MagazineResponseDTO) toDetailDTO(mediaRepository.save(magazine));
    }

    // ==================== CANCELLAZIONE ====================

    @Transactional
    public void delete(UUID mediaId) {
        mediaRepository.delete(findById(mediaId));
    }

    // ==================== REGOLE DI BUSINESS ====================

    private void validateCommon(NewMediaDTO body) {
        if (body.publicationYear() != null
                && body.publicationYear() > Year.now().getValue())
            throw new BadRequestException("L'anno di pubblicazione non può essere nel futuro");
    }

    /** Impedisce di modificare un film passando dall'endpoint dei libri. */
    private <T extends Media> T requireType(Media media, Class<T> expected) {
        if (!expected.isInstance(media))
            throw new BadRequestException("Il media " + media.getId()
                    + " non è un " + expected.getSimpleName().toLowerCase());
        return expected.cast(media);
    }

    // ==================== MAPPING ====================

    /** Valorizza i sette campi comuni, qualunque sia il sottotipo. */
    private void applyCommonFields(Media media, NewMediaDTO body) {
        Category category = categoryService.findById(body.categoryId());
        Branch branch = branchService.findById(body.branchId());

        boolean isNew = media.getId() == null;
        int delta = body.totalCopies() - media.getTotalCopies();

        media.setTitle(body.title());
        media.setPublicationYear(body.publicationYear());
        media.setDescription(body.description());
        media.setLanguage(body.language());
        media.setTotalCopies(body.totalCopies());
        media.setCategory(category);
        media.setBranch(branch);

        if (isNew) {
            media.setAvailableCopies(body.totalCopies());
        } else {
            // in modifica le copie disponibili seguono la variazione del totale,
            // senza mai scendere sotto zero: quelle in prestito restano fuori
            media.setAvailableCopies(Math.max(0, media.getAvailableCopies() + delta));
        }
    }


    private MediaSummaryDTO toSummaryDTO(Media media) {
        return new MediaSummaryDTO(
                media.getId(),
                media.getMediaType(),
                media.getTitle(),
                media.getPublicationYear(),
                media.getCoverUrl(),
                media.getCategory().getName(),
                media.getBranch().getName(),
                media.getTotalCopies(),
                media.getAvailableCopies(),
                media.getAvailableCopies() > 0);
    }

    private MediaResponseDTO toDetailDTO(Media media) {
        CategoryResponseDTO category = new CategoryResponseDTO(
                media.getCategory().getId(),
                media.getCategory().getName(),
                media.getCategory().getDescription());

        BranchSummaryDTO branch = new BranchSummaryDTO(
                media.getBranch().getId(),
                media.getBranch().getName(),
                media.getBranch().getAddress().getCity());

        return switch (media) {
            case Book book -> new BookResponseDTO(
                    book.getId(), "BOOK", book.getTitle(), book.getPublicationYear(),
                    book.getDescription(), book.getCoverUrl(), book.getLanguage(),
                    book.getTotalCopies(), book.getAvailableCopies(), book.getAddedAt(),
                    category, branch,
                    book.getIsbn(), book.getPageCount(), book.getPublisher());

            case Movie movie -> new MovieResponseDTO(
                    movie.getId(), "MOVIE", movie.getTitle(), movie.getPublicationYear(),
                    movie.getDescription(), movie.getCoverUrl(), movie.getLanguage(),
                    movie.getTotalCopies(), movie.getAvailableCopies(), movie.getAddedAt(),
                    category, branch,
                    movie.getDurationMinutes(), movie.getFormat(), movie.getMinimumAge());

            case Magazine magazine -> new MagazineResponseDTO(
                    magazine.getId(), "MAGAZINE", magazine.getTitle(),
                    magazine.getPublicationYear(), magazine.getDescription(),
                    magazine.getCoverUrl(), magazine.getLanguage(),
                    magazine.getTotalCopies(), magazine.getAvailableCopies(),
                    magazine.getAddedAt(), category, branch,
                    magazine.getIssn(), magazine.getIssueNumber(), magazine.getPeriodicity());

            default -> throw new IllegalStateException(
                    "Sottotipo di Media non gestito: " + media.getClass().getSimpleName());
        };
    }
}
