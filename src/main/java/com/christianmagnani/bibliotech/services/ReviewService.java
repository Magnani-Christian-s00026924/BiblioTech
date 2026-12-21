package com.christianmagnani.bibliotech.services;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.christianmagnani.bibliotech.entities.Media;
import com.christianmagnani.bibliotech.entities.Review;
import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.exceptions.BadRequestException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.payloads.MediaBriefDTO;
import com.christianmagnani.bibliotech.payloads.NewReviewDTO;
import com.christianmagnani.bibliotech.payloads.ReviewResponseDTO;
import com.christianmagnani.bibliotech.payloads.UserSummaryDTO;
import com.christianmagnani.bibliotech.repositories.LoanRepository;
import com.christianmagnani.bibliotech.repositories.ReviewRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final LoanRepository loanRepository;
    private final UserService userService;
    private final MediaService mediaService;
    private final OwnershipChecker ownership;

    public ReviewService(ReviewRepository reviewRepository,
                         LoanRepository loanRepository,
                         UserService userService,
                         MediaService mediaService,
                         OwnershipChecker ownership) {
        this.ownership = ownership;
        this.reviewRepository = reviewRepository;
        this.loanRepository = loanRepository;
        this.userService = userService;
        this.mediaService = mediaService;
    }

    // ==================== LETTURA ====================

    @Transactional(readOnly = true)
    public Page<ReviewResponseDTO> search(int page, int size, String sortBy,
                                          UUID userId, UUID mediaId) {
        if (size > 50) size = 50;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return reviewRepository.search(userId, mediaId, pageable).map(this::toDTO);
    }

    public Review findById(UUID reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new NotFoundException(reviewId));
    }

    @Transactional(readOnly = true)
    public ReviewResponseDTO findByIdAsDTO(UUID reviewId) {
        return toDTO(reviewRepository.findByIdWithRelations(reviewId)
                .orElseThrow(() -> new NotFoundException(reviewId)));
    }

    @Transactional(readOnly = true)
    public Double averageRatingOf(UUID mediaId) {
        mediaService.findById(mediaId);
        return reviewRepository.averageRatingOf(mediaId);
    }

    // ==================== SCRITTURA ====================

    @Transactional
    public ReviewResponseDTO save(NewReviewDTO body, User currentUser) {
        User user = userService.findById(currentUser.getId());
        Media media = mediaService.findById(body.mediaId());

        // si recensisce solo cio' che si e' letto o visto
        if (!loanRepository.existsByUser_IdAndMedia_Id(user.getId(), media.getId()))
            throw new BadRequestException("Puoi recensire solo i media che hai preso in prestito");

        if (reviewRepository.existsByUser_IdAndMedia_Id(user.getId(), media.getId()))
            throw new BadRequestException("Hai già recensito \"" + media.getTitle()
                    + "\": puoi modificare la recensione esistente");

        Review review = new Review(user, media, body.rating(), body.comment());
        return toDTO(reviewRepository.save(review));
    }

    @Transactional
    public ReviewResponseDTO update(UUID reviewId, NewReviewDTO body, User currentUser) {
        Review review = findById(reviewId);
        ownership.requireOwner(currentUser, review.getUser().getId(), "la recensione");

        review.setRating(body.rating());
        review.setComment(body.comment());
        review.setUpdatedAt(LocalDateTime.now());
        return toDTO(reviewRepository.save(review));
    }

    @Transactional
    public void delete(UUID reviewId, User currentUser) {
        Review review = findById(reviewId);
        // il proprietario la cancella, un ADMIN puo' moderare
        if (currentUser.getRole() != com.christianmagnani.bibliotech.enums.Role.ADMIN)
            ownership.requireOwner(currentUser, review.getUser().getId(), "la recensione");
        reviewRepository.delete(review);
    }

    // ==================== MAPPING ====================

    private ReviewResponseDTO toDTO(Review r) {
        return new ReviewResponseDTO(
                r.getId(),
                new UserSummaryDTO(r.getUser().getId(), r.getUser().getFirstName(),
                        r.getUser().getLastName(), r.getUser().getEmail()),
                new MediaBriefDTO(r.getMedia().getId(), r.getMedia().getMediaType(),
                        r.getMedia().getTitle()),
                r.getRating(),
                r.getComment(),
                r.getCreatedAt(),
                r.getUpdatedAt());
    }
}
