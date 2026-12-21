package com.christianmagnani.bibliotech.controllers;

import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.payloads.NewReviewDTO;
import com.christianmagnani.bibliotech.payloads.ReviewResponseDTO;
import com.christianmagnani.bibliotech.services.ReviewService;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /** Le recensioni sono pubbliche fra gli utenti autenticati: servono a scegliere cosa leggere. */
    @GetMapping
    public Page<ReviewResponseDTO> search(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID mediaId) {
        return reviewService.search(page, size, sortBy, userId, mediaId);
    }

    @GetMapping("/me")
    public Page<ReviewResponseDTO> myReviews(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy) {
        return reviewService.search(page, size, sortBy, currentUser.getId(), null);
    }

    @GetMapping("/{reviewId}")
    public ReviewResponseDTO getById(@PathVariable UUID reviewId) {
        return reviewService.findByIdAsDTO(reviewId);
    }

    @GetMapping("/average/{mediaId}")
    public Map<String, Object> averageRating(@PathVariable UUID mediaId) {
        Double media = reviewService.averageRatingOf(mediaId);
        return Map.of("mediaId", mediaId,
                      "averageRating", media == null ? 0.0 : Math.round(media * 100) / 100.0,
                      "hasReviews", media != null);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponseDTO create(@RequestBody @Validated NewReviewDTO body,
                                    @AuthenticationPrincipal User currentUser) {
        return reviewService.save(body, currentUser);
    }

    @PutMapping("/{reviewId}")
    public ReviewResponseDTO update(@PathVariable UUID reviewId,
                                    @RequestBody @Validated NewReviewDTO body,
                                    @AuthenticationPrincipal User currentUser) {
        return reviewService.update(reviewId, body, currentUser);
    }

    /** La cancella il proprietario; un ADMIN puo' moderare quelle altrui. */
    @DeleteMapping("/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID reviewId,
                       @AuthenticationPrincipal User currentUser) {
        reviewService.delete(reviewId, currentUser);
    }
}
