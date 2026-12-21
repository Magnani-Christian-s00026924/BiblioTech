package com.christianmagnani.bibliotech.entities;

import com.christianmagnani.bibliotech.enums.MediaFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "movies")
public class Movie extends Media {

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MediaFormat format;

    @Column(name = "minimum_age")
    private Integer minimumAge;

    @Override
    public String getMediaType() {
        return "MOVIE";
    }

    public Movie() {
    }

    public Movie(String title, Integer publicationYear, String description,
                 String language, int totalCopies, Category category, Branch branch,
                 Integer durationMinutes, MediaFormat format, Integer minimumAge) {
        super(title, publicationYear, description, language, totalCopies, category, branch);
        this.durationMinutes = durationMinutes;
        this.format = format;
        this.minimumAge = minimumAge;
    }


    public Integer getDurationMinutes() {
        return durationMinutes;
    }
    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
    public MediaFormat getFormat() {
        return format;
    }
    public void setFormat(MediaFormat format) {
        this.format = format;
    }
    public Integer getMinimumAge() {
        return minimumAge;
    }
    public void setMinimumAge(Integer minimumAge) {
        this.minimumAge = minimumAge;
    }
}