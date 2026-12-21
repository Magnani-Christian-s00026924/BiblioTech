package com.christianmagnani.bibliotech.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.christianmagnani.bibliotech.entities.Loan;
import com.christianmagnani.bibliotech.enums.LoanStatus;
import com.christianmagnani.bibliotech.payloads.LoanCountByStatusDTO;
import com.christianmagnani.bibliotech.payloads.MostBorrowedDTO;
import com.christianmagnani.bibliotech.payloads.TopBorrowerDTO;

@Repository
public interface LoanRepository extends JpaRepository<Loan, UUID> {

    // ---------- derived query ----------

    long countByUser_IdAndStatus(UUID userId, LoanStatus status);

    boolean existsByUser_IdAndMedia_IdAndStatus(UUID userId, UUID mediaId, LoanStatus status);

    /** Ha mai preso in prestito questo media, in qualunque stato? */
    boolean existsByUser_IdAndMedia_Id(UUID userId, UUID mediaId);

    // ---------- JPQL con JOIN FETCH ----------

    @Query(value = """
            SELECT l FROM Loan l
            JOIN FETCH l.user u
            JOIN FETCH l.media m
            LEFT JOIN FETCH l.processedBy
            WHERE (:userId IS NULL OR u.id = :userId)
              AND (:mediaId IS NULL OR m.id = :mediaId)
              AND (:status IS NULL OR l.status = :status)
            """,
            countQuery = """
            SELECT COUNT(l) FROM Loan l
            WHERE (:userId IS NULL OR l.user.id = :userId)
              AND (:mediaId IS NULL OR l.media.id = :mediaId)
              AND (:status IS NULL OR l.status = :status)
            """)
    Page<Loan> search(@Param("userId") UUID userId,
                      @Param("mediaId") UUID mediaId,
                      @Param("status") LoanStatus status,
                      Pageable pageable);

    @Query("""
            SELECT l FROM Loan l
            JOIN FETCH l.user
            JOIN FETCH l.media
            LEFT JOIN FETCH l.processedBy
            WHERE l.id = :id
            """)
    Optional<Loan> findByIdWithRelations(@Param("id") UUID id);

    // ---------- aggregazioni per le statistiche ----------

    @Query("""
            SELECT new com.christianmagnani.bibliotech.payloads.LoanCountByStatusDTO(l.status, COUNT(l))
            FROM Loan l
            GROUP BY l.status
            ORDER BY COUNT(l) DESC
            """)
    List<LoanCountByStatusDTO> countGroupedByStatus();

    @Query("""
            SELECT new com.christianmagnani.bibliotech.payloads.MostBorrowedDTO(m.id, m.title, COUNT(l))
            FROM Loan l JOIN l.media m
            GROUP BY m.id, m.title
            ORDER BY COUNT(l) DESC
            """)
    List<MostBorrowedDTO> mostBorrowed(Pageable pageable);

    @Query("""
            SELECT new com.christianmagnani.bibliotech.payloads.TopBorrowerDTO(u.id, u.firstName, u.lastName, u.email, COUNT(l))
            FROM Loan l JOIN l.user u
            GROUP BY u.id, u.firstName, u.lastName, u.email
            HAVING COUNT(l) >= :minimo
            ORDER BY COUNT(l) DESC
            """)
    List<TopBorrowerDTO> topBorrowers(@Param("minimo") long minimo, Pageable pageable);

    @Query("""
            SELECT l FROM Loan l
            JOIN FETCH l.user JOIN FETCH l.media
            WHERE l.returnDate IS NULL AND l.dueDate < :oggi AND l.status IN ('ACTIVE', 'OVERDUE')
            ORDER BY l.dueDate ASC
            """)
    List<Loan> findOverdue(@Param("oggi") LocalDate oggi);
}
