package com.christianmagnani.bibliotech.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.christianmagnani.bibliotech.entities.Review;
import com.christianmagnani.bibliotech.payloads.RatingByCategoryDTO;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {

    boolean existsByUser_IdAndMedia_Id(UUID userId, UUID mediaId);

    @Query(value = """
            SELECT r FROM Review r
            JOIN FETCH r.user u
            JOIN FETCH r.media m
            WHERE (:userId IS NULL OR u.id = :userId)
              AND (:mediaId IS NULL OR m.id = :mediaId)
            """,
            countQuery = """
            SELECT COUNT(r) FROM Review r
            WHERE (:userId IS NULL OR r.user.id = :userId)
              AND (:mediaId IS NULL OR r.media.id = :mediaId)
            """)
    Page<Review> search(@Param("userId") UUID userId,
                        @Param("mediaId") UUID mediaId,
                        Pageable pageable);

    @Query("SELECT r FROM Review r JOIN FETCH r.user JOIN FETCH r.media WHERE r.id = :id")
    Optional<Review> findByIdWithRelations(@Param("id") UUID id);

    /** Voto medio di un media: null se non ci sono ancora recensioni. */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.media.id = :mediaId")
    Double averageRatingOf(@Param("mediaId") UUID mediaId);

    @Query("""
            SELECT new com.christianmagnani.bibliotech.payloads.RatingByCategoryDTO(c.name, AVG(r.rating), COUNT(r))
            FROM Review r JOIN r.media m JOIN m.category c
            GROUP BY c.name
            HAVING COUNT(r) >= :minRecensioni
            ORDER BY AVG(r.rating) DESC
            """)
    List<RatingByCategoryDTO> ratingByCategory(@Param("minRecensioni") long minRecensioni);
}
