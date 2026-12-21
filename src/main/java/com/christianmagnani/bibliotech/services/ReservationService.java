package com.christianmagnani.bibliotech.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.christianmagnani.bibliotech.entities.Media;
import com.christianmagnani.bibliotech.entities.Reservation;
import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.enums.LoanStatus;
import com.christianmagnani.bibliotech.enums.ReservationStatus;
import com.christianmagnani.bibliotech.exceptions.BadRequestException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.payloads.LoanResponseDTO;
import com.christianmagnani.bibliotech.payloads.MediaBriefDTO;
import com.christianmagnani.bibliotech.payloads.NewLoanDTO;
import com.christianmagnani.bibliotech.payloads.NewReservationDTO;
import com.christianmagnani.bibliotech.payloads.ReservationResponseDTO;
import com.christianmagnani.bibliotech.payloads.UserSummaryDTO;
import com.christianmagnani.bibliotech.repositories.LoanRepository;
import com.christianmagnani.bibliotech.repositories.ReservationRepository;

@Service
public class ReservationService {

    /** Stati in cui una prenotazione e' ancora "aperta". */
    private static final List<ReservationStatus> APERTE =
            List.of(ReservationStatus.PENDING, ReservationStatus.READY);

    private final ReservationRepository reservationRepository;
    private final LoanRepository loanRepository;
    private final UserService userService;
    private final MediaService mediaService;
    private final LoanService loanService;
    private final OwnershipChecker ownership;

    public ReservationService(ReservationRepository reservationRepository,
                              LoanRepository loanRepository,
                              UserService userService,
                              MediaService mediaService,
                              LoanService loanService,
                              OwnershipChecker ownership) {
        this.ownership = ownership;
        this.reservationRepository = reservationRepository;
        this.loanRepository = loanRepository;
        this.userService = userService;
        this.mediaService = mediaService;
        this.loanService = loanService;
    }

    // ==================== LETTURA ====================

    @Transactional(readOnly = true)
    public Page<ReservationResponseDTO> search(int page, int size, String sortBy,
                                               UUID userId, UUID mediaId,
                                               ReservationStatus status) {
        if (size > 50) size = 50;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return reservationRepository.search(userId, mediaId, status, pageable).map(this::toDTO);
    }

    public Reservation findById(UUID reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException(reservationId));
    }

    @Transactional(readOnly = true)
    public ReservationResponseDTO findByIdAsDTO(UUID reservationId, User currentUser) {
        Reservation r = reservationRepository.findByIdWithRelations(reservationId)
                .orElseThrow(() -> new NotFoundException(reservationId));
        ownership.requireOwnerOrStaff(currentUser, r.getUser().getId(), "alla prenotazione");
        return toDTO(r);
    }

    // ==================== PRENOTAZIONE ====================

    @Transactional
    public ReservationResponseDTO create(NewReservationDTO body, User currentUser) {
        User user = userService.findById(currentUser.getId());
        Media media = mediaService.findById(body.mediaId());

        if (!user.isActive())
            throw new BadRequestException("L'utente è disattivato e non può prenotare");

        // si prenota solo cio' che non e' disponibile: altrimenti lo si prende e basta
        if (media.getAvailableCopies() > 0)
            throw new BadRequestException("Ci sono " + media.getAvailableCopies()
                    + " copie disponibili di \"" + media.getTitle()
                    + "\": puoi prenderlo in prestito direttamente");

        if (loanRepository.existsByUser_IdAndMedia_IdAndStatus(
                user.getId(), media.getId(), LoanStatus.ACTIVE))
            throw new BadRequestException("Hai già in prestito \"" + media.getTitle() + "\"");

        if (reservationRepository.existsByUser_IdAndMedia_IdAndStatusIn(
                user.getId(), media.getId(), APERTE))
            throw new BadRequestException("Hai già una prenotazione aperta su \""
                    + media.getTitle() + "\"");

        // ultimo posto in coda
        long inCoda = reservationRepository.countByMedia_IdAndStatus(
                media.getId(), ReservationStatus.PENDING);

        Reservation reservation = new Reservation(user, media, (int) inCoda + 1);
        return toDTO(reservationRepository.save(reservation));
    }

    // ==================== ANNULLAMENTO ====================

    @Transactional
    public ReservationResponseDTO cancel(UUID reservationId, User currentUser) {
        Reservation reservation = findById(reservationId);
        ownership.requireOwnerOrStaff(currentUser, reservation.getUser().getId(),
                "alla prenotazione");

        if (!APERTE.contains(reservation.getStatus()))
            throw new BadRequestException("La prenotazione è già in stato "
                    + reservation.getStatus() + " e non può essere annullata");

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setQueuePosition(null);
        reservationRepository.save(reservation);

        riordinaCoda(reservation.getMedia().getId());
        return toDTO(reservation);
    }

    // ==================== RITIRO: diventa un prestito ====================

    @Transactional
    public LoanResponseDTO fulfill(UUID reservationId, User staff) {
        Reservation reservation = findById(reservationId);

        if (reservation.getStatus() != ReservationStatus.READY)
            throw new BadRequestException("La prenotazione è in stato "
                    + reservation.getStatus() + ": è ritirabile solo quando è READY");

        if (reservation.getExpiresAt() != null
                && reservation.getExpiresAt().isBefore(LocalDateTime.now())) {
            reservation.setStatus(ReservationStatus.EXPIRED);
            reservation.setQueuePosition(null);
            reservationRepository.save(reservation);
            throw new BadRequestException("La prenotazione è scaduta il "
                    + reservation.getExpiresAt().toLocalDate());
        }

        reservation.setStatus(ReservationStatus.FULFILLED);
        reservation.setQueuePosition(null);
        reservationRepository.save(reservation);

        // chi era dietro avanza di un posto
        riordinaCoda(reservation.getMedia().getId());

        return loanService.create(new NewLoanDTO(reservation.getUser().getId(),
                                                 reservation.getMedia().getId()), staff);
    }

    // ==================== SUPPORTO ====================

    /** Dopo un annullamento la coda ha un buco: si rinumera dall'alto. */
    private void riordinaCoda(UUID mediaId) {
        List<Reservation> coda = reservationRepository
                .findByMedia_IdAndStatusOrderByQueuePositionAsc(mediaId,
                        ReservationStatus.PENDING);
        int posizione = 1;
        for (Reservation r : coda) {
            r.setQueuePosition(posizione++);
            reservationRepository.save(r);
        }
    }

    // ==================== MAPPING ====================

    private ReservationResponseDTO toDTO(Reservation r) {
        return new ReservationResponseDTO(
                r.getId(),
                new UserSummaryDTO(r.getUser().getId(), r.getUser().getFirstName(),
                        r.getUser().getLastName(), r.getUser().getEmail()),
                new MediaBriefDTO(r.getMedia().getId(), r.getMedia().getMediaType(),
                        r.getMedia().getTitle()),
                r.getReservedAt(),
                r.getExpiresAt(),
                r.getStatus(),
                r.getQueuePosition());
    }
}
