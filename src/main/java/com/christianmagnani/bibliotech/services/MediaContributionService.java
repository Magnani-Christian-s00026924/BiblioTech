package com.christianmagnani.bibliotech.services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.christianmagnani.bibliotech.entities.Author;
import com.christianmagnani.bibliotech.entities.Media;
import com.christianmagnani.bibliotech.entities.MediaContribution;
import com.christianmagnani.bibliotech.exceptions.BadRequestException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.payloads.AuthorSummaryDTO;
import com.christianmagnani.bibliotech.payloads.ContributionResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewContributionDTO;
import com.christianmagnani.bibliotech.repositories.MediaContributionRepository;

@Service
public class MediaContributionService {

    private final MediaContributionRepository contributionRepository;
    private final MediaService mediaService;
    private final AuthorService authorService;

    public MediaContributionService(MediaContributionRepository contributionRepository,
                                    MediaService mediaService,
                                    AuthorService authorService) {
        this.contributionRepository = contributionRepository;
        this.mediaService = mediaService;
        this.authorService = authorService;
    }

    @Transactional(readOnly = true)
    public List<ContributionResponseDTO> findByMedia(UUID mediaId) {
        mediaService.findById(mediaId);   // 404 se il media non esiste
        return contributionRepository.findByMediaWithAuthor(mediaId).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public ContributionResponseDTO add(UUID mediaId, NewContributionDTO body) {
        Media media = mediaService.findById(mediaId);
        Author author = authorService.findById(body.authorId());

        if (contributionRepository.existsByMedia_IdAndAuthor_IdAndRole(
                mediaId, author.getId(), body.role()))
            throw new BadRequestException(author.getFirstName() + " " + author.getLastName()
                    + " è già indicato come " + body.role() + " di \"" + media.getTitle() + "\"");

        MediaContribution contribution =
                new MediaContribution(media, author, body.role(), body.displayOrder());
        return toDTO(contributionRepository.save(contribution));
    }

    @Transactional
    public void remove(UUID mediaId, UUID contributionId) {
        MediaContribution contribution = contributionRepository.findById(contributionId)
                .orElseThrow(() -> new NotFoundException(contributionId));

        if (!contribution.getMedia().getId().equals(mediaId))
            throw new BadRequestException("Il contributo " + contributionId
                    + " non appartiene al media " + mediaId);

        contributionRepository.delete(contribution);
    }

    private ContributionResponseDTO toDTO(MediaContribution c) {
        Author a = c.getAuthor();
        return new ContributionResponseDTO(
                c.getId(),
                new AuthorSummaryDTO(a.getId(), a.getFirstName(), a.getLastName(), a.getPhotoUrl()),
                c.getRole(),
                c.getDisplayOrder());
    }
}
