package com.christianmagnani.bibliotech.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import com.christianmagnani.bibliotech.enums.ReservationStatus;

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

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "media_id", nullable = false)
    private Media media;

    @Column(name = "reserved_at", nullable = false, updatable = false)
    private LocalDateTime reservedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(name = "queue_position")
    private Integer queuePosition;

    public Reservation() {
    }

    public Reservation(User user, Media media, Integer queuePosition) {
        this.user = user;
        this.media = media;
        this.queuePosition = queuePosition;
        this.reservedAt = LocalDateTime.now();
        this.status = ReservationStatus.PENDING;
    }


    public UUID getId() {
        return id;
    }  
    public LocalDateTime getReservedAt() {
            return reservedAt;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public Media getMedia() {
        return media;
    }
    public void setMedia(Media media) {
        this.media = media;
    }
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
    public ReservationStatus getStatus() {
        return status;
    }
    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
    public Integer getQueuePosition() {
        return queuePosition;
    }
    public void setQueuePosition(Integer queuePosition) {
        this.queuePosition = queuePosition;
    }
}