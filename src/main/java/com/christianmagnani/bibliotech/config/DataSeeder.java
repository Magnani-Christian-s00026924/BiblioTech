package com.christianmagnani.bibliotech.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.christianmagnani.bibliotech.entities.Address;
import com.christianmagnani.bibliotech.entities.Author;
import com.christianmagnani.bibliotech.entities.Book;
import com.christianmagnani.bibliotech.entities.Branch;
import com.christianmagnani.bibliotech.entities.Category;
import com.christianmagnani.bibliotech.entities.Fine;
import com.christianmagnani.bibliotech.entities.Loan;
import com.christianmagnani.bibliotech.entities.Magazine;
import com.christianmagnani.bibliotech.entities.Media;
import com.christianmagnani.bibliotech.entities.MediaContribution;
import com.christianmagnani.bibliotech.entities.Movie;
import com.christianmagnani.bibliotech.entities.Reservation;
import com.christianmagnani.bibliotech.entities.Review;
import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.enums.ContributionRole;
import com.christianmagnani.bibliotech.enums.LoanStatus;
import com.christianmagnani.bibliotech.enums.MediaFormat;
import com.christianmagnani.bibliotech.enums.Periodicity;
import com.christianmagnani.bibliotech.enums.ReservationStatus;
import com.christianmagnani.bibliotech.enums.Role;
import com.christianmagnani.bibliotech.repositories.AuthorRepository;
import com.christianmagnani.bibliotech.repositories.BranchRepository;
import com.christianmagnani.bibliotech.repositories.CategoryRepository;
import com.christianmagnani.bibliotech.repositories.FineRepository;
import com.christianmagnani.bibliotech.repositories.LoanRepository;
import com.christianmagnani.bibliotech.repositories.MediaContributionRepository;
import com.christianmagnani.bibliotech.repositories.MediaRepository;
import com.christianmagnani.bibliotech.repositories.ReservationRepository;
import com.christianmagnani.bibliotech.repositories.ReviewRepository;
import com.christianmagnani.bibliotech.repositories.UserRepository;

/**
 * Popola il database al primo avvio, se e' vuoto. Si disattiva con app.seed.enabled=false.
 * CommandLineRunner viene eseguito da Spring a contesto gia' inizializzato.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String PASSWORD = "Password1";

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BranchRepository branchRepository;
    private final AuthorRepository authorRepository;
    private final MediaRepository mediaRepository;
    private final MediaContributionRepository contributionRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final ReviewRepository reviewRepository;
    private final FineRepository fineRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, CategoryRepository categoryRepository, BranchRepository branchRepository, AuthorRepository authorRepository, MediaRepository mediaRepository, MediaContributionRepository contributionRepository, LoanRepository loanRepository, ReservationRepository reservationRepository, ReviewRepository reviewRepository, FineRepository fineRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.branchRepository = branchRepository;
        this.authorRepository = authorRepository;
        this.mediaRepository = mediaRepository;
        this.contributionRepository = contributionRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.reviewRepository = reviewRepository;
        this.fineRepository = fineRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database gia' popolato: seed saltato");
            return;
        }
        log.info("Database vuoto: popolamento in corso...");

        // ---------- utenti ----------
        User admin = utente("Anna", "Ferrari", "admin@bibliotech.it", Role.ADMIN, LocalDate.of(1985, 3, 14), "3331112233");
        User laura = utente("Laura", "Conti", "laura@bibliotech.it", Role.LIBRARIAN, LocalDate.of(1990, 7, 2), "3334445566");
        User marco = utente("Marco", "Bianchi", "marco@bibliotech.it", Role.LIBRARIAN, LocalDate.of(1988, 11, 23), "3337778899");
        User mario = utente("Mario", "Rossi", "mario@example.it", Role.MEMBER, LocalDate.of(1995, 1, 30), "3401112233");
        User lucia = utente("Lucia", "Verdi", "lucia@example.it", Role.MEMBER, LocalDate.of(1999, 5, 18), "3404445566");
        User paolo = utente("Paolo", "Gallo", "paolo@example.it", Role.MEMBER, LocalDate.of(1978, 9, 9), "3407778899");
        User sara = utente("Sara", "Moretti", "sara@example.it", Role.MEMBER, LocalDate.of(2001, 2, 4), "3401239876");
        userRepository.saveAll(List.of(admin, laura, marco, mario, lucia, paolo, sara));

        // ---------- categorie ----------
        Category narrativa = categoria("Narrativa", "Romanzi e racconti");
        Category saggistica = categoria("Saggistica", "Opere di non fiction");
        Category ragazzi = categoria("Ragazzi", "Letture per bambini e adolescenti");
        Category cinema = categoria("Cinema", "Film e documentari");
        Category attualita = categoria("Attualita'", "Periodici di informazione");
        categoryRepository.saveAll(List.of(narrativa, saggistica, ragazzi, cinema, attualita));

        // ---------- sedi ----------
        Branch centrale = sede("Sede Centrale", "Via Dante 12", "Milano", "20121", "MI", "02 1234567", LocalTime.of(9, 0), LocalTime.of(19, 0));
        Branch navigli = sede("Succursale Navigli", "Ripa di Porta Ticinese 45", "Milano", "20143", "MI", "02 7654321", LocalTime.of(14, 0), LocalTime.of(20, 0));
        branchRepository.saveAll(List.of(centrale, navigli));

        // ---------- autori ----------
        Author calvino = autore("Italo", "Calvino", "Italiana", LocalDate.of(1923, 10, 15), LocalDate.of(1985, 9, 19));
        Author eco = autore("Umberto", "Eco", "Italiana", LocalDate.of(1932, 1, 5), LocalDate.of(2016, 2, 19));
        Author ferrante = autore("Elena", "Ferrante", "Italiana", null, null);
        Author rodari = autore("Gianni", "Rodari", "Italiana", LocalDate.of(1920, 10, 23), LocalDate.of(1980, 4, 14));
        Author nolan = autore("Christopher", "Nolan", "Britannica", LocalDate.of(1970, 7, 30), null);
        Author sorrentino = autore("Paolo", "Sorrentino", "Italiana", LocalDate.of(1970, 5, 31), null);
        authorRepository.saveAll(List.of(calvino, eco, ferrante, rodari, nolan, sorrentino));

        // ---------- catalogo ----------
        Book barone = libro("Il barone rampante", 1957, "Cosimo Piovasco di Rondo' decide a dodici anni di salire su un albero e non scendere mai piu'.", 4, narrativa, centrale, "9788804668237", 288, "Mondadori");
        Book cittaInvisibili = libro("Le citta' invisibili", 1972, "Marco Polo descrive a Kublai Khan citta' impossibili.", 3, narrativa, centrale, "9788804682486", 176, "Mondadori");
        Book nomeRosa = libro("Il nome della rosa", 1980, "Un'indagine in un'abbazia benedettina del Trecento.", 5, narrativa, centrale, "9788845292613", 624, "Bompiani");
        Book amicaGeniale = libro("L'amica geniale", 2011, "L'amicizia fra Lila e Lenu' in un rione di Napoli.", 6, narrativa, navigli, "9788866320328", 331, "E/O");
        Book grammatica = libro("Grammatica della fantasia", 1973, "Introduzione all'arte di inventare storie.", 2, saggistica, centrale, "9788806219710", 192, "Einaudi");
        Book favole = libro("Favole al telefono", 1962, "Storie brevi che un papa' racconta al telefono.", 4, ragazzi, navigli, "9788806220495", 200, "Einaudi");

        Movie inception = film("Inception", 2010, "Un ladro di sogni affronta l'ultima missione.", 3, cinema, centrale, 148, MediaFormat.BLU_RAY, 13);
        Movie grandeBellezza = film("La grande bellezza", 2013, "Jep Gambardella attraversa una Roma decadente.", 2, cinema, navigli, 142, MediaFormat.DVD, 14);
        Movie interstellar = film("Interstellar", 2014, "Un viaggio oltre il sistema solare per salvare l'umanita'.", 2, cinema, centrale, 169, MediaFormat.BLU_RAY, 10);

        Magazine focus = rivista("Focus", 2026, "Mensile di divulgazione scientifica.", 8, attualita, centrale, "1234-567X", 412, Periodicity.MONTHLY);
        Magazine internazionale = rivista("Internazionale", 2026, "Settimanale di giornalismo dal mondo.", 10, attualita, navigli, "1122-334X", 1598, Periodicity.WEEKLY);

        mediaRepository.saveAll(List.of(barone, cittaInvisibili, nomeRosa, amicaGeniale, grammatica, favole, inception, grandeBellezza, interstellar, focus, internazionale));

        // ---------- chi ha scritto cosa ----------
        contributionRepository.saveAll(List.of(
                new MediaContribution(barone, calvino, ContributionRole.AUTHOR, 1),
                new MediaContribution(cittaInvisibili, calvino, ContributionRole.AUTHOR, 1),
                new MediaContribution(nomeRosa, eco, ContributionRole.AUTHOR, 1),
                new MediaContribution(amicaGeniale, ferrante, ContributionRole.AUTHOR, 1),
                new MediaContribution(grammatica, rodari, ContributionRole.AUTHOR, 1),
                new MediaContribution(favole, rodari, ContributionRole.AUTHOR, 1),
                new MediaContribution(inception, nolan, ContributionRole.DIRECTOR, 1),
                new MediaContribution(inception, nolan, ContributionRole.SCREENWRITER, 2),
                new MediaContribution(interstellar, nolan, ContributionRole.DIRECTOR, 1),
                new MediaContribution(grandeBellezza, sorrentino, ContributionRole.DIRECTOR, 1)));

        // ---------- prestiti in stati diversi ----------
        Loan attivo1 = prestito(mario, barone, laura, LocalDate.now().minusDays(5), 30, null, LoanStatus.ACTIVE, 0);
        Loan attivo2 = prestito(mario, inception, laura, LocalDate.now().minusDays(2), 30, null, LoanStatus.ACTIVE, 0);
        Loan attivo3 = prestito(lucia, nomeRosa, marco, LocalDate.now().minusDays(10), 30, null, LoanStatus.ACTIVE, 1);
        Loan scaduto1 = prestito(paolo, grammatica, laura, LocalDate.now().minusDays(45), 30, null, LoanStatus.OVERDUE, 0);
        Loan scaduto2 = prestito(sara, focus, marco, LocalDate.now().minusDays(60), 30, null, LoanStatus.OVERDUE, 0);
        Loan reso1 = prestito(mario, cittaInvisibili, laura, LocalDate.now().minusDays(90), 30, LocalDate.now().minusDays(65), LoanStatus.RETURNED, 0);
        Loan reso2 = prestito(lucia, barone, laura, LocalDate.now().minusDays(120), 30, LocalDate.now().minusDays(95), LoanStatus.RETURNED, 0);
        Loan reso3 = prestito(lucia, amicaGeniale, marco, LocalDate.now().minusDays(80), 30, LocalDate.now().minusDays(40), LoanStatus.RETURNED, 1);
        Loan reso4 = prestito(paolo, inception, laura, LocalDate.now().minusDays(70), 30, LocalDate.now().minusDays(55), LoanStatus.RETURNED, 0);
        Loan reso5 = prestito(sara, barone, marco, LocalDate.now().minusDays(150), 30, LocalDate.now().minusDays(130), LoanStatus.RETURNED, 0);
        Loan reso6 = prestito(mario, favole, laura, LocalDate.now().minusDays(200), 30, LocalDate.now().minusDays(180), LoanStatus.RETURNED, 0);
        Loan smarrito = prestito(paolo, grandeBellezza, marco, LocalDate.now().minusDays(180), 30, null, LoanStatus.LOST, 0);
        loanRepository.saveAll(List.of(attivo1, attivo2, attivo3, scaduto1, scaduto2, reso1, reso2, reso3, reso4, reso5, reso6, smarrito));

        // le copie fuori: quelle attive, scadute e smarrite
        scalaCopia(barone);
        scalaCopia(inception);
        scalaCopia(nomeRosa);
        scalaCopia(grammatica);
        scalaCopia(focus);
        grandeBellezza.setTotalCopies(grandeBellezza.getTotalCopies() - 1);

        // ---------- sanzioni ----------
        fineRepository.saveAll(List.of(
                sanzione(reso3, new BigDecimal("5.00"), "Restituzione in ritardo di 10 giorni", LocalDateTime.now().minusDays(40), false),
                sanzione(reso5, new BigDecimal("2.50"), "Restituzione in ritardo di 5 giorni", LocalDateTime.now().minusDays(130), true),
                sanzione(scaduto1, new BigDecimal("7.50"), "Prestito scaduto da 15 giorni", LocalDateTime.now().minusDays(15), false),
                sanzione(smarrito, new BigDecimal("20.00"), "Smarrimento di \"La grande bellezza\"", LocalDateTime.now().minusDays(150), false)));

        // ---------- prenotazioni ----------
        reservationRepository.saveAll(List.of(
                prenotazione(lucia, inception, 1, ReservationStatus.PENDING, null),
                prenotazione(sara, inception, 2, ReservationStatus.PENDING, null),
                prenotazione(paolo, nomeRosa, 1, ReservationStatus.READY, LocalDateTime.now().plusDays(2))));

        // ---------- recensioni ----------
        reviewRepository.saveAll(List.of(
                recensione(mario, cittaInvisibili, 5, "Un libro che si rilegge ogni volta diverso."),
                recensione(lucia, barone, 5, "Il mio Calvino preferito."),
                recensione(sara, barone, 4, "Bello, ma la parte centrale rallenta."),
                recensione(lucia, amicaGeniale, 4, "Scrittura asciutta e precisa."),
                recensione(paolo, inception, 5, "Da rivedere almeno due volte."),
                recensione(mario, favole, 4, "Perfette da leggere ai bambini.")));

        log.info("Seed completato: {} utenti, {} media, {} prestiti", userRepository.count(), mediaRepository.count(), loanRepository.count());
        log.info("Credenziali di prova — admin@bibliotech.it / laura@bibliotech.it / mario@example.it — password: {}", PASSWORD);
    }

    // ---------- costruttori----------

    private User utente(String nome, String cognome, String email, Role ruolo, LocalDate nascita, String telefono) {
        User u = new User(nome, cognome, email, passwordEncoder.encode(PASSWORD), nascita, telefono);
        u.setRole(ruolo);
        return u;
    }

    private Category categoria(String nome, String descrizione) {
        return new Category(nome, descrizione);
    }

    private Branch sede(String nome, String via, String citta, String cap, String prov, String tel, LocalTime apertura, LocalTime chiusura) {
        return new Branch(nome, new Address(via, citta, cap, prov), tel, nome.toLowerCase().replace(" ", ".") + "@bibliotech.it", apertura, chiusura);
    }

    private Author autore(String nome, String cognome, String nazionalita, LocalDate nascita, LocalDate morte) {
        Author a = new Author(nome, cognome, null, nascita, nazionalita);
        a.setDeathDate(morte);
        return a;
    }

    private void comuni(Media m, String titolo, Integer anno, String descrizione, int copie, Category categoria, Branch sede) {
        m.setTitle(titolo);
        m.setPublicationYear(anno);
        m.setDescription(descrizione);
        m.setLanguage("Italiano");
        m.setTotalCopies(copie);
        m.setAvailableCopies(copie);
        m.setCategory(categoria);
        m.setBranch(sede);
    }

    private Book libro(String titolo, Integer anno, String descrizione, int copie, Category categoria, Branch sede, String isbn, Integer pagine, String editore) {
        Book b = new Book();
        comuni(b, titolo, anno, descrizione, copie, categoria, sede);
        b.setIsbn(isbn);
        b.setPageCount(pagine);
        b.setPublisher(editore);
        return b;
    }

    private Movie film(String titolo, Integer anno, String descrizione, int copie, Category categoria, Branch sede, Integer durata, MediaFormat formato, Integer etaMinima) {
        Movie m = new Movie();
        comuni(m, titolo, anno, descrizione, copie, categoria, sede);
        m.setDurationMinutes(durata);
        m.setFormat(formato);
        m.setMinimumAge(etaMinima);
        return m;
    }

    private Magazine rivista(String titolo, Integer anno, String descrizione, int copie, Category categoria, Branch sede, String issn, Integer numero, Periodicity periodicita) {
        Magazine r = new Magazine();
        comuni(r, titolo, anno, descrizione, copie, categoria, sede);
        r.setIssn(issn);
        r.setIssueNumber(numero);
        r.setPeriodicity(periodicita);
        return r;
    }

    private Loan prestito(User utente, Media media, User bibliotecario, LocalDate inizio, int giorni, LocalDate reso, LoanStatus stato, int rinnovi) {
        Loan l = new Loan(utente, media, bibliotecario, giorni);
        l.setLoanDate(inizio);
        l.setDueDate(inizio.plusDays(giorni));
        l.setReturnDate(reso);
        l.setStatus(stato);
        l.setRenewalCount(rinnovi);
        return l;
    }

    private void scalaCopia(Media m) {
        m.setAvailableCopies(Math.max(0, m.getAvailableCopies() - 1));
    }

    private Fine sanzione(Loan prestito, BigDecimal importo, String note, LocalDateTime emessa, boolean pagata) {
        Fine f = new Fine(prestito, importo, note);
        if (pagata) {
            f.setStatus(com.christianmagnani.bibliotech.enums.FineStatus.PAID);
            f.setPaidAt(emessa.plusDays(3));
        }
        return f;
    }

    private Reservation 
    prenotazione(User utente, Media media, int posizione, ReservationStatus stato, LocalDateTime scadenza) {
        Reservation r = new Reservation(utente, media, posizione);
        r.setStatus(stato);
        r.setExpiresAt(scadenza);
        return r;
    }

    private Review recensione(User utente, Media media, int voto, String commento) {
        return new Review(utente, media, voto, commento);
    }
}
