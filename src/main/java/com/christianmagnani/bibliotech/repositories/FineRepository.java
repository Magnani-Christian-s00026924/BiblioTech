package com.christianmagnani.bibliotech.repositories;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.christianmagnani.bibliotech.entities.Fine;
import com.christianmagnani.bibliotech.enums.FineStatus;

@Repository
public interface FineRepository extends JpaRepository<Fine, UUID> {

    Optional<Fine> findByLoan_Id(UUID loanId);

    @Query(value = """
            SELECT f FROM Fine f
            JOIN FETCH f.loan l
            JOIN FETCH l.user u
            JOIN FETCH l.media m
            WHERE (:userId IS NULL OR u.id = :userId)
              AND (:status IS NULL OR f.status = :status)
            """,
            countQuery = """
            SELECT COUNT(f) FROM Fine f
            WHERE (:userId IS NULL OR f.loan.user.id = :userId)
              AND (:status IS NULL OR f.status = :status)
            """)
    Page<Fine> search(@Param("userId") UUID userId,
                      @Param("status") FineStatus status,
                      Pageable pageable);

    @Query("""
            SELECT f FROM Fine f
            JOIN FETCH f.loan l JOIN FETCH l.user JOIN FETCH l.media
            WHERE f.id = :id
            """)
    Optional<Fine> findByIdWithRelations(@Param("id") UUID id);

    /** Totale ancora da pagare da parte di un utente. */
    @Query("""
            SELECT COALESCE(SUM(f.amount), 0) FROM Fine f
            WHERE f.loan.user.id = :userId AND f.status = 'UNPAID'
            """)
    BigDecimal totalUnpaidBy(@Param("userId") UUID userId);

    /**
     * Incasso delle sanzioni mese per mese. Query NATIVA: DATE_TRUNC e TO_CHAR
     * sono funzioni di PostgreSQL che JPQL non conosce.
     */
    @Query(value = """
            SELECT TO_CHAR(DATE_TRUNC('month', issued_at), 'YYYY-MM') AS mese,
                   COUNT(*) AS quante,
                   COALESCE(SUM(amount), 0) AS totale
            FROM fines
            GROUP BY DATE_TRUNC('month', issued_at)
            ORDER BY 1 DESC
            LIMIT 12
            """, nativeQuery = true)
    List<Object[]> monthlyTotals();
}
