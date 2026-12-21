package com.christianmagnani.bibliotech.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.christianmagnani.bibliotech.entities.MediaContribution;
import com.christianmagnani.bibliotech.enums.ContributionRole;

@Repository
public interface MediaContributionRepository extends JpaRepository<MediaContribution, UUID> {

    boolean existsByMedia_IdAndAuthor_IdAndRole(UUID mediaId, UUID authorId,
                                                 ContributionRole role);

    /** Contributi di un media, con l'autore gia' caricato e in ordine di visualizzazione. */
    @Query("""
            SELECT c FROM MediaContribution c
            JOIN FETCH c.author
            WHERE c.media.id = :mediaId
            ORDER BY c.displayOrder ASC NULLS LAST, c.role ASC
            """)
    List<MediaContribution> findByMediaWithAuthor(@Param("mediaId") UUID mediaId);
}
