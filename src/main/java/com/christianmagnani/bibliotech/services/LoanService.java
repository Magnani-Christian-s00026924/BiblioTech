package com.christianmagnani.bibliotech.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.christianmagnani.bibliotech.entities.Book;
import com.christianmagnani.bibliotech.entities.Fine;
import com.christianmagnani.bibliotech.entities.Loan;
import com.christianmagnani.bibliotech.entities.Magazine;
import com.christianmagnani.bibliotech.entities.Media;
import com.christianmagnani.bibliotech.entities.Movie;
import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.enums.LoanStatus;
import com.christianmagnani.bibliotech.enums.ReservationStatus;
import com.christianmagnani.bibliotech.exceptions.BadRequestException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.payloads.LoanResponseDTO;
import com.christianmagnani.bibliotech.payloads.MediaBriefDTO;
import com.christianmagnani.bibliotech.payloads.NewLoanDTO;
import com.christianmagnani.bibliotech.payloads.UserSummaryDTO;
import com.christianmagnani.bibliotech.repositories.FineRepository;
import com.christianmagnani.bibliotech.repositories.LoanRepository;
import com.christianmagnani.bibliotech.repositories.ReservationRepository;

@Service
public class LoanService {

    // ---------- parametri del regolamento della biblioteca ----------
    private static final int LOAN_DURATION_DAYS = 30;
    private static final int RENEWAL_DAYS = 15;
    private static final int MAX_RENEWALS = 2;
    private static final int MAX_ACTIVE_LOANS = 5;
    private static final BigDecimal FINE_PER_DAY = new BigDecimal("0.50");
    private static final int PICKUP_DAYS = 3;
    private static final BigDecimal LOST_ITEM_FINE = new BigDecimal("20.00");

    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final UserService userService;
    private final MediaService mediaService;
    private final OwnershipChecker ownership;

    public LoanService(LoanRepository loanRepository,
                       FineRepository fineRepository,
                       ReservationRepository reservationRepository,
                       UserService userService,
                       MediaService mediaService,
                       OwnershipChecker ownership) {
        this.ownership = ownership;
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.userService = userService;
        this.mediaService = mediaService;
    }

    // ==================== LETTURA ====================

    @Transactional(readOnly = true)
    public Page<LoanResponseDTO> search(int page, int size, String sortBy,
                                        UUID userId, UUID mediaId, LoanStatus status) {
        if (size > 50) size = 50;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return loanRepository.search(userId, mediaId, status, pageable).map(this::toDTO);
    }

    public Loan findById(UUID loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new NotFoundException(loanId));
    }

    @Transactional(readOnly = true)
    public LoanResponseDTO findByIdAsDTO(UUID loanId, User current) {
        Loan loan = loanRepository.findByIdWithRelations(loanId)
                .orElseThrow(() -> new NotFoundException(loanId));
        ownership.requireOwnerOrStaff(current, loan.getUser().getId(), "al prestito");
        return toDTO(loan);
    }

    // ==================== APERTURA DEL PRESTITO ====================

    @Transactional
    public LoanResponseDTO create(NewLoanDTO body, User processedBy) {
        User user = userService.findById(body.userId());
        Media media = mediaService.findById(body.mediaId());

        if (!user.isActive())
            throw new BadRequestException("L'utente è disattivato e non può prendere prestiti");

        if (media.getAvailableCopies() <= 0)
            throw new BadRequestException("Nessuna copia disponibile di \"" + media.getTitle()
                    + "\". Puoi prenotarlo");

        long attivi = loanRepository.countByUser_IdAndStatus(user.getId(), LoanStatus.ACTIVE);
        if (attivi >= MAX_ACTIVE_LOANS)
            throw new BadRequestException("Hai già " + attivi + " prestiti attivi: il massimo è "
                    + MAX_ACTIVE_LOANS);

        if (loanRepository.existsByUser_IdAndMedia_IdAndStatus(
                user.getId(), media.getId(), LoanStatus.ACTIVE))
            throw new BadRequestException("Hai già in prestito \"" + media.getTitle() + "\"");

        // una copia esce dallo scaffale
        media.setAvailableCopies(media.getAvailableCopies() - 1);

        Loan loan = new Loan(user, media, processedBy, LOAN_DURATION_DAYS);
        return toDTO(loanRepository.save(loan));
    }

    // ==================== RESTITUZIONE ====================

    @Transactional
    public LoanResponseDTO returnLoan(UUID loanId) {
        Loan loan = findById(loanId);

        if (loan.getReturnDate() != null)
            throw new BadRequestException("Questo prestito risulta già restituito il "
                    + loan.getReturnDate());

        LocalDate today = LocalDate.now();
        loan.setReturnDate(today);
        loan.setStatus(LoanStatus.RETURNED);

        // la copia torna disponibile, senza mai superare il totale
        Media media = loan.getMedia();
        media.setAvailableCopies(Math.min(media.getTotalCopies(), media.getAvailableCopies() + 1));

        // sanzione automatica se la restituzione è in ritardo
        if (today.isAfter(loan.getDueDate())) {
            long giorni = ChronoUnit.DAYS.between(loan.getDueDate(), today);
            BigDecimal importo = FINE_PER_DAY.multiply(BigDecimal.valueOf(giorni));
            fineRepository.save(new Fine(loan, importo,
                    "Restituzione in ritardo di " + giorni + " giorni"));
        }

        // chi era primo in coda ora puo' venire a ritirare
        rendiRitirabilePrimoInCoda(media);

        return toDTO(loanRepository.save(loan));
    }

    /**
     * Quando una copia torna, la prima prenotazione PENDING passa a READY e
     * l'utente ha PICKUP_DAYS giorni per presentarsi. Nessuna notifica viene
     * inviata: lo stato e' esposto da GET /reservations/me, sta al client mostrarlo.
     * Usa ReservationRepository e non ReservationService di proposito: quel service
     * dipende gia' da LoanService, e due service che si iniettano a vicenda
     * sono una dipendenza circolare che Spring non riesce a risolvere.
     */
    private void rendiRitirabilePrimoInCoda(Media media) {
        reservationRepository
                .findFirstByMedia_IdAndStatusOrderByQueuePositionAsc(
                        media.getId(), ReservationStatus.PENDING)
                .ifPresent(prenotazione -> {
                    prenotazione.setStatus(ReservationStatus.READY);
                    prenotazione.setExpiresAt(LocalDateTime.now().plusDays(PICKUP_DAYS));
                    reservationRepository.save(prenotazione);
                });
    }

    // ==================== RINNOVO ====================

    @Transactional
    public LoanResponseDTO renew(UUID loanId, User current) {
        Loan loan = findById(loanId);
        ownership.requireOwnerOrStaff(current, loan.getUser().getId(), "al prestito");

        if (loan.getStatus() != LoanStatus.ACTIVE)
            throw new BadRequestException("Si possono rinnovare solo i prestiti attivi");

        if (loan.isOverdue())
            throw new BadRequestException("Il prestito è scaduto il " + loan.getDueDate()
                    + ": va restituito, non rinnovato");

        if (loan.getRenewalCount() >= MAX_RENEWALS)
            throw new BadRequestException("Hai già rinnovato " + MAX_RENEWALS
                    + " volte: il prestito non è più rinnovabile");

        loan.setDueDate(loan.getDueDate().plusDays(RENEWAL_DAYS));
        loan.setRenewalCount(loan.getRenewalCount() + 1);

        return toDTO(loanRepository.save(loan));
    }

    // ==================== DICHIARAZIONE DI SMARRIMENTO ====================

    @Transactional
    public LoanResponseDTO markAsLost(UUID loanId) {
        Loan loan = findById(loanId);

        if (loan.getStatus() == LoanStatus.RETURNED)
            throw new BadRequestException("Il prestito è già stato restituito");

        // senza questo controllo una seconda chiamata farebbe calare le copie un'altra volta
        if (loan.getStatus() == LoanStatus.LOST)
            throw new BadRequestException("Il prestito è già segnato come smarrito");

        loan.setStatus(LoanStatus.LOST);

        // la copia non torna disponibile: è persa, quindi cala anche il totale
        Media media = loan.getMedia();
        media.setTotalCopies(Math.max(0, media.getTotalCopies() - 1));

        // chi perde una copia la rimborsa. Una sanzione sola per prestito: Fine.loan
        // è @OneToOne con unique = true, il database rifiuterebbe la seconda
        if (fineRepository.findByLoan_Id(loan.getId()).isEmpty())
            fineRepository.save(new Fine(loan, LOST_ITEM_FINE, "Smarrimento di \"" + media.getTitle() + "\""));

        return toDTO(loanRepository.save(loan));
    }

    // ==================== MAPPING ====================


    private UserSummaryDTO toUserDTO(User user) {
        if (user == null) return null;
        return new UserSummaryDTO(user.getId(), user.getFirstName(),
                user.getLastName(), user.getEmail());
    }

    LoanResponseDTO toDTO(Loan loan) {
        boolean overdue = loan.isOverdue();
        long daysOverdue = overdue
                ? ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now())
                : 0;

        return new LoanResponseDTO(
                loan.getId(),
                toUserDTO(loan.getUser()),
                new MediaBriefDTO(loan.getMedia().getId(), loan.getMedia().getMediaType(),
                        loan.getMedia().getTitle()),
                toUserDTO(loan.getProcessedBy()),
                loan.getLoanDate(),
                loan.getDueDate(),
                loan.getReturnDate(),
                loan.getStatus(),
                loan.getRenewalCount(),
                overdue,
                daysOverdue);
    }
}
