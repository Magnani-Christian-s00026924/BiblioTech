package com.christianmagnani.bibliotech.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.christianmagnani.bibliotech.entities.Reservation;
import com.christianmagnani.bibliotech.enums.ReservationStatus;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    // ---------- derived query ----------

    List<Reservation> findByMedia_IdAndStatusOrderByQueuePositionAsc(UUID mediaId,
                                                                     ReservationStatus status);

    long countByMedia_IdAndStatus(UUID mediaId, ReservationStatus status);

    /** Una persona non puo' avere due prenotazioni aperte sullo stesso media. */
    boolean existsByUser_IdAndMedia_IdAndStatusIn(UUID userId, UUID mediaId,
                                                  List<ReservationStatus> statuses);

    /** La prima della coda: serve quando una copia torna disponibile. */
    Optional<Reservation> findFirstByMedia_IdAndStatusOrderByQueuePositionAsc(
            UUID mediaId, ReservationStatus status);

    // ---------- JPQL con JOIN FETCH ----------

    @Query(value = """
            SELECT r FROM Reservation r
            JOIN FETCH r.user u
            JOIN FETCH r.media m
            WHERE (:userId IS NULL OR u.id = :userId)
              AND (:mediaId IS NULL OR m.id = :mediaId)
              AND (:status IS NULL OR r.status = :status)
            """,
            countQuery = """
            SELECT COUNT(r) FROM Reservation r
            WHERE (:userId IS NULL OR r.user.id = :userId)
              AND (:mediaId IS NULL OR r.media.id = :mediaId)
              AND (:status IS NULL OR r.status = :status)
            """)
    Page<Reservation> search(@Param("userId") UUID userId,
                             @Param("mediaId") UUID mediaId,
                             @Param("status") ReservationStatus status,
                             Pageable pageable);

    @Query("SELECT r FROM Reservation r JOIN FETCH r.user JOIN FETCH r.media WHERE r.id = :id")
    Optional<Reservation> findByIdWithRelations(@Param("id") UUID id);
}
