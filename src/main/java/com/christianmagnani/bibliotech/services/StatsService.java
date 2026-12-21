package com.christianmagnani.bibliotech.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.christianmagnani.bibliotech.entities.Book;
import com.christianmagnani.bibliotech.entities.Magazine;
import com.christianmagnani.bibliotech.entities.Movie;
import com.christianmagnani.bibliotech.payloads.CatalogueStatsDTO;
import com.christianmagnani.bibliotech.payloads.LoanCountByStatusDTO;
import com.christianmagnani.bibliotech.payloads.LoanResponseDTO;
import com.christianmagnani.bibliotech.payloads.MonthlyFinesDTO;
import com.christianmagnani.bibliotech.payloads.MostBorrowedDTO;
import com.christianmagnani.bibliotech.payloads.RatingByCategoryDTO;
import com.christianmagnani.bibliotech.payloads.TopBorrowerDTO;
import com.christianmagnani.bibliotech.repositories.FineRepository;
import com.christianmagnani.bibliotech.repositories.LoanRepository;
import com.christianmagnani.bibliotech.repositories.MediaRepository;
import com.christianmagnani.bibliotech.repositories.ReviewRepository;

@Service
public class StatsService {

    private final LoanRepository loanRepository;
    private final ReviewRepository reviewRepository;
    private final FineRepository fineRepository;
    private final MediaRepository mediaRepository;
    private final LoanService loanService;

    public StatsService(LoanRepository loanRepository, ReviewRepository reviewRepository, FineRepository fineRepository, MediaRepository mediaRepository, LoanService loanService) {
        this.loanRepository = loanRepository;
        this.reviewRepository = reviewRepository;
        this.fineRepository = fineRepository;
        this.mediaRepository = mediaRepository;
        this.loanService = loanService;
    }

    @Transactional(readOnly = true)
    public List<LoanCountByStatusDTO> loansByStatus() {
        return loanRepository.countGroupedByStatus();
    }

    @Transactional(readOnly = true)
    public List<MostBorrowedDTO> mostBorrowed(int limit) {
        return loanRepository.mostBorrowed(PageRequest.of(0, Math.min(limit, 50)));
    }

    @Transactional(readOnly = true)
    public List<TopBorrowerDTO> topBorrowers(int limit, long minimo) {
        return loanRepository.topBorrowers(minimo, PageRequest.of(0, Math.min(limit, 50)));
    }

    @Transactional(readOnly = true)
    public List<RatingByCategoryDTO> ratingByCategory(long minRecensioni) {
        return reviewRepository.ratingByCategory(minRecensioni);
    }

    @Transactional(readOnly = true)
    public List<LoanResponseDTO> overdueLoans() {
        return loanRepository.findOverdue(LocalDate.now()).stream().map(loanService::toDTO).toList();
    }

    // la native query restituisce righe grezze: le trasformiamo noi in DTO
    @Transactional(readOnly = true)
    public List<MonthlyFinesDTO> monthlyFines() {
        return fineRepository.monthlyTotals().stream()
                .map(riga -> new MonthlyFinesDTO((String) riga[0], ((Number) riga[1]).longValue(), (BigDecimal) riga[2]))
                .toList();
    }

    @Transactional(readOnly = true)
    public CatalogueStatsDTO catalogue() {
        long libri = mediaRepository.countByType(Book.class);
        long film = mediaRepository.countByType(Movie.class);
        long riviste = mediaRepository.countByType(Magazine.class);
        return new CatalogueStatsDTO(libri + film + riviste, libri, film, riviste, mediaRepository.countAvailable(), mediaRepository.sumTotalCopies());
    }
}
