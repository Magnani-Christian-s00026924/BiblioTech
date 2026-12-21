package com.christianmagnani.bibliotech.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.christianmagnani.bibliotech.entities.Media;

@Repository
public interface MediaRepository extends JpaRepository<Media, UUID> {

    // ---------- JPQL: ricerca combinata + JOIN FETCH contro l'N+1 ----------

    /**
     * Ricerca di catalogo: ogni filtro e' facoltativo e si disattiva passando null.
     * Il JOIN FETCH carica categoria e sede nella stessa query, evitando una
     * query aggiuntiva per ogni riga del risultato (problema N+1).
     * La countQuery e' separata perche' per contare le righe le join non servono.
     */
    @Query(value = """
            SELECT m FROM Media m
            JOIN FETCH m.category c
            JOIN FETCH m.branch b
            WHERE LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%'))
              AND (:categoryId IS NULL OR c.id = :categoryId)
              AND (:branchId IS NULL OR b.id = :branchId)
              AND (:onlyAvailable = FALSE OR m.availableCopies > 0)
              AND (:tipo IS NULL OR TYPE(m) = :tipo)
            """,
            countQuery = """
            SELECT COUNT(m) FROM Media m
            WHERE LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%'))
              AND (:categoryId IS NULL OR m.category.id = :categoryId)
              AND (:branchId IS NULL OR m.branch.id = :branchId)
              AND (:onlyAvailable = FALSE OR m.availableCopies > 0)
              AND (:tipo IS NULL OR TYPE(m) = :tipo)
            """)
    Page<Media> search(@Param("title") String title, @Param("categoryId") UUID categoryId, @Param("branchId") UUID branchId, @Param("onlyAvailable") boolean onlyAvailable, @Param("tipo") Class<? extends Media> tipo, Pageable pageable);

    /** Dettaglio con categoria e sede gia' caricate: una query sola. */
    @Query("SELECT m FROM Media m JOIN FETCH m.category JOIN FETCH m.branch WHERE m.id = :id")
    Optional<Media> findByIdWithRelations(@Param("id") UUID id);

    @Query("SELECT COUNT(m) FROM Media m WHERE TYPE(m) = :tipo")
    long countByType(@Param("tipo") Class<? extends Media> tipo);

    @Query("SELECT COUNT(m) FROM Media m WHERE m.availableCopies > 0")
    long countAvailable();

    @Query("SELECT COALESCE(SUM(m.totalCopies), 0) FROM Media m")
    long sumTotalCopies();
}
