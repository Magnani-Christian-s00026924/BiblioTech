package com.christianmagnani.bibliotech.controllers;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.christianmagnani.bibliotech.payloads.CatalogueStatsDTO;
import com.christianmagnani.bibliotech.payloads.LoanCountByStatusDTO;
import com.christianmagnani.bibliotech.payloads.LoanResponseDTO;
import com.christianmagnani.bibliotech.payloads.MonthlyFinesDTO;
import com.christianmagnani.bibliotech.payloads.MostBorrowedDTO;
import com.christianmagnani.bibliotech.payloads.RatingByCategoryDTO;
import com.christianmagnani.bibliotech.payloads.TopBorrowerDTO;
import com.christianmagnani.bibliotech.services.StatsService;

// Il cruscotto della biblioteca: tutti i numeri li calcola il database, non Java.
@RestController
@RequestMapping("/stats")
@PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/catalogue")
    public CatalogueStatsDTO catalogue() {
        return statsService.catalogue();
    }

    @GetMapping("/loans-by-status")
    public List<LoanCountByStatusDTO> loansByStatus() {
        return statsService.loansByStatus();
    }

    @GetMapping("/most-borrowed")
    public List<MostBorrowedDTO> mostBorrowed(@RequestParam(defaultValue = "10") int limit) {
        return statsService.mostBorrowed(limit);
    }

    @GetMapping("/top-borrowers")
    public List<TopBorrowerDTO> topBorrowers(@RequestParam(defaultValue = "10") int limit, @RequestParam(defaultValue = "1") long minLoans) {
        return statsService.topBorrowers(limit, minLoans);
    }

    @GetMapping("/rating-by-category")
    public List<RatingByCategoryDTO> ratingByCategory(@RequestParam(defaultValue = "1") long minReviews) {
        return statsService.ratingByCategory(minReviews);
    }

    @GetMapping("/overdue-loans")
    public List<LoanResponseDTO> overdueLoans() {
        return statsService.overdueLoans();
    }

    @GetMapping("/monthly-fines")
    public List<MonthlyFinesDTO> monthlyFines() {
        return statsService.monthlyFines();
    }
}
