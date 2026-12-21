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
import com.christianmagnani.bibliotech.enums.LoanStatus;
import com.christianmagnani.bibliotech.payloads.LoanResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewLoanDTO;
import com.christianmagnani.bibliotech.services.LoanService;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    /** Elenco completo: solo lo staff puo' vedere i prestiti di tutti. */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public Page<LoanResponseDTO> search(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "loanDate") String sortBy,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID mediaId,
            @RequestParam(required = false) LoanStatus status) {
        return loanService.search(page, size, sortBy, userId, mediaId, status);
    }

    /** I propri prestiti: l'id non arriva dal client, viene dal token. */
    @GetMapping("/me")
    public Page<LoanResponseDTO> myLoans(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "loanDate") String sortBy,
            @RequestParam(required = false) LoanStatus status) {
        return loanService.search(page, size, sortBy, currentUser.getId(), null, status);
    }

    @GetMapping("/{loanId}")
    public LoanResponseDTO getById(@PathVariable UUID loanId,
                                   @AuthenticationPrincipal User currentUser) {
        return loanService.findByIdAsDTO(loanId, currentUser);
    }

    /** Il prestito lo registra il bibliotecario, che risulta come processedBy. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public LoanResponseDTO create(@RequestBody @Validated NewLoanDTO body,
                                  @AuthenticationPrincipal User currentUser) {
        return loanService.create(body, currentUser);
    }

    @PatchMapping("/{loanId}/return")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public LoanResponseDTO returnLoan(@PathVariable UUID loanId) {
        return loanService.returnLoan(loanId);
    }

    /** Il rinnovo lo puo' fare l'utente stesso: il controllo e' nel service. */
    @PatchMapping("/{loanId}/renew")
    public LoanResponseDTO renew(@PathVariable UUID loanId,
                                 @AuthenticationPrincipal User currentUser) {
        return loanService.renew(loanId, currentUser);
    }

    @PatchMapping("/{loanId}/lost")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public LoanResponseDTO markAsLost(@PathVariable UUID loanId) {
        return loanService.markAsLost(loanId);
    }
}
