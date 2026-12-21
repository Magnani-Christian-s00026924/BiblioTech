package com.christianmagnani.bibliotech.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.access.prepost.PreAuthorize;

import com.christianmagnani.bibliotech.payloads.ContributionResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewContributionDTO;
import com.christianmagnani.bibliotech.services.MediaContributionService;

/** I contributi esistono solo dentro un media: per questo il path e' annidato. */
@RestController
@RequestMapping("/media/{mediaId}/contributions")
public class MediaContributionController {

    private final MediaContributionService contributionService;

    public MediaContributionController(MediaContributionService contributionService) {
        this.contributionService = contributionService;
    }

    @GetMapping
    public List<ContributionResponseDTO> getByMedia(@PathVariable UUID mediaId) {
        return contributionService.findByMedia(mediaId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public ContributionResponseDTO add(@PathVariable UUID mediaId,
                                       @RequestBody @Validated NewContributionDTO body) {
        return contributionService.add(mediaId, body);
    }

    @DeleteMapping("/{contributionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public void remove(@PathVariable UUID mediaId, @PathVariable UUID contributionId) {
        contributionService.remove(mediaId, contributionId);
    }
}
