package com.christianmagnani.bibliotech.entities;

import java.util.UUID;

import com.christianmagnani.bibliotech.enums.ContributionRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "media_contributions",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_media_author_role",
        columnNames = { "media_id", "author_id", "role" }
    )
)
public class MediaContribution {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "media_id", nullable = false)
    private Media media;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContributionRole role;

    @Column(name = "display_order")
    private Integer displayOrder;

    public MediaContribution() {
    }

    public MediaContribution(Media media, Author author,
                             ContributionRole role, Integer displayOrder) {
        this.media = media;
        this.author = author;
        this.role = role;
        this.displayOrder = displayOrder;
    }

    public UUID getId() {
        return id;
    }
    public Media getMedia() {
        return media;
    }
    public void setMedia(Media media) {
        this.media = media;
    }
    public Author getAuthor() {
        return author;
    }
    public void setAuthor(Author author) {
        this.author = author;
    }
    public ContributionRole getRole() {
        return role;
    }
    public void setRole(ContributionRole role) {
        this.role = role;
    }
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

}