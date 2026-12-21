package com.christianmagnani.bibliotech.controllers;

import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.christianmagnani.bibliotech.entities.User;

import com.christianmagnani.bibliotech.enums.FineStatus;
import com.christianmagnani.bibliotech.payloads.FineResponseDTO;
import com.christianmagnani.bibliotech.services.FineService;

@RestController
@RequestMapping("/fines")
public class FineController {

    private final FineService fineService;

    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public Page<FineResponseDTO> search(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "issuedAt") String sortBy,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) FineStatus status) {
        return fineService.search(page, size, sortBy, userId, status);
    }

    /** Le proprie sanzioni e il proprio debito: l'id viene dal token. */
    @GetMapping("/me")
    public Page<FineResponseDTO> myFines(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "issuedAt") String sortBy,
            @RequestParam(required = false) FineStatus status) {
        return fineService.search(page, size, sortBy, currentUser.getId(), status);
    }

    @GetMapping("/me/total-unpaid")
    public Map<String, Object> myTotalUnpaid(@AuthenticationPrincipal User currentUser) {
        return Map.of("userId", currentUser.getId(),
                      "totalUnpaid", fineService.totalUnpaidBy(currentUser.getId()));
    }

    @GetMapping("/{fineId}")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public FineResponseDTO getById(@PathVariable UUID fineId) {
        return fineService.findByIdAsDTO(fineId);
    }

    /** Quanto deve ancora pagare un utente: SUM calcolata dal database. */
    @GetMapping("/total-unpaid/{userId}")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public Map<String, Object> totalUnpaid(@PathVariable UUID userId) {
        return Map.of("userId", userId, "totalUnpaid", fineService.totalUnpaidBy(userId));
    }

    @PatchMapping("/{fineId}/pay")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public FineResponseDTO pay(@PathVariable UUID fineId) {
        return fineService.pay(fineId);
    }

    /** Condonare una multa e' un atto di favore: solo l'ADMIN. */
    @PatchMapping("/{fineId}/waive")
    @PreAuthorize("hasAuthority('ADMIN')")
    public FineResponseDTO waive(@PathVariable UUID fineId,
                                 @RequestParam(required = false) String reason) {
        return fineService.waive(fineId, reason);
    }
}
