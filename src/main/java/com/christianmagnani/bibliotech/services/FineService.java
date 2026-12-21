package com.christianmagnani.bibliotech.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.christianmagnani.bibliotech.entities.Fine;
import com.christianmagnani.bibliotech.entities.Loan;
import com.christianmagnani.bibliotech.enums.FineStatus;
import com.christianmagnani.bibliotech.exceptions.BadRequestException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.payloads.FineResponseDTO;
import com.christianmagnani.bibliotech.payloads.MediaBriefDTO;
import com.christianmagnani.bibliotech.payloads.UserSummaryDTO;
import com.christianmagnani.bibliotech.repositories.FineRepository;

/**
 * Le sanzioni non si creano da un endpoint: nascono automaticamente quando un
 * prestito viene restituito in ritardo (vedi LoanService.returnLoan).
 * Qui si consultano, si pagano e si condonano.
 */
@Service
public class FineService {

    private final FineRepository fineRepository;

    public FineService(FineRepository fineRepository) {
        this.fineRepository = fineRepository;
    }

    @Transactional(readOnly = true)
    public Page<FineResponseDTO> search(int page, int size, String sortBy,
                                        UUID userId, FineStatus status) {
        if (size > 50) size = 50;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return fineRepository.search(userId, status, pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public FineResponseDTO findByIdAsDTO(UUID fineId) {
        return toDTO(fineRepository.findByIdWithRelations(fineId)
                .orElseThrow(() -> new NotFoundException(fineId)));
    }

    @Transactional(readOnly = true)
    public BigDecimal totalUnpaidBy(UUID userId) {
        return fineRepository.totalUnpaidBy(userId);
    }

    @Transactional
    public FineResponseDTO pay(UUID fineId) {
        Fine fine = findById(fineId);
        if (fine.getStatus() != FineStatus.UNPAID)
            throw new BadRequestException("La sanzione è già in stato " + fine.getStatus());

        fine.setStatus(FineStatus.PAID);
        fine.setPaidAt(LocalDateTime.now());
        return toDTO(fineRepository.save(fine));
    }

    @Transactional
    public FineResponseDTO waive(UUID fineId, String reason) {
        Fine fine = findById(fineId);
        if (fine.getStatus() != FineStatus.UNPAID)
            throw new BadRequestException("La sanzione è già in stato " + fine.getStatus());

        fine.setStatus(FineStatus.WAIVED);
        fine.setNotes((fine.getNotes() == null ? "" : fine.getNotes() + " — ")
                + "Condonata: " + (reason == null || reason.isBlank() ? "nessuna motivazione" : reason));
        return toDTO(fineRepository.save(fine));
    }

    private Fine findById(UUID fineId) {
        return fineRepository.findById(fineId)
                .orElseThrow(() -> new NotFoundException(fineId));
    }

    private FineResponseDTO toDTO(Fine f) {
        Loan loan = f.getLoan();
        return new FineResponseDTO(
                f.getId(),
                loan.getId(),
                new UserSummaryDTO(loan.getUser().getId(), loan.getUser().getFirstName(),
                        loan.getUser().getLastName(), loan.getUser().getEmail()),
                new MediaBriefDTO(loan.getMedia().getId(), loan.getMedia().getMediaType(),
                        loan.getMedia().getTitle()),
                loan.getDueDate(),
                loan.getReturnDate(),
                f.getAmount(),
                f.getStatus(),
                f.getIssuedAt(),
                f.getPaidAt(),
                f.getNotes());
    }
}
