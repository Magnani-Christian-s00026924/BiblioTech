package com.christianmagnani.bibliotech.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.enums.ReservationStatus;
import com.christianmagnani.bibliotech.payloads.LoanResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewReservationDTO;
import com.christianmagnani.bibliotech.payloads.ReservationResponseDTO;
import com.christianmagnani.bibliotech.services.ReservationService;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public Page<ReservationResponseDTO> search(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "reservedAt") String sortBy,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID mediaId,
            @RequestParam(required = false) ReservationStatus status) {
        return reservationService.search(page, size, sortBy, userId, mediaId, status);
    }

    @GetMapping("/me")
    public Page<ReservationResponseDTO> myReservations(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "reservedAt") String sortBy,
            @RequestParam(required = false) ReservationStatus status) {
        return reservationService.search(page, size, sortBy, currentUser.getId(), null, status);
    }

    @GetMapping("/{reservationId}")
    public ReservationResponseDTO getById(@PathVariable UUID reservationId,
                                          @AuthenticationPrincipal User currentUser) {
        return reservationService.findByIdAsDTO(reservationId, currentUser);
    }

    /** Si prenota per se' stessi: l'utente viene dal token, non dal payload. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO create(@RequestBody @Validated NewReservationDTO body,
                                         @AuthenticationPrincipal User currentUser) {
        return reservationService.create(body, currentUser);
    }

    @PatchMapping("/{reservationId}/cancel")
    public ReservationResponseDTO cancel(@PathVariable UUID reservationId,
                                         @AuthenticationPrincipal User currentUser) {
        return reservationService.cancel(reservationId, currentUser);
    }

    /** Il ritiro avviene al banco: lo registra il bibliotecario. */
    @PatchMapping("/{reservationId}/fulfill")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public LoanResponseDTO fulfill(@PathVariable UUID reservationId,
                                   @AuthenticationPrincipal User currentUser) {
        return reservationService.fulfill(reservationId, currentUser);
    }
}
