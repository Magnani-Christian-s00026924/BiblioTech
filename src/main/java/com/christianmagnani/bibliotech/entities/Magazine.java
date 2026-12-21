package com.christianmagnani.bibliotech.entities;

import com.christianmagnani.bibliotech.enums.Periodicity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "magazines")
public class Magazine extends Media {

    @Column(length = 20)
    private String issn;

    @Column(name = "issue_number", nullable = false)
    private Integer issueNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Periodicity periodicity;

    @Override
    public String getMediaType() {
        return "MAGAZINE";
    }

    public Magazine() {
    }

    public Magazine(String title, Integer publicationYear, String description,
                    String language, int totalCopies, Category category, Branch branch,
                    String issn, Integer issueNumber, Periodicity periodicity) {
        super(title, publicationYear, description, language, totalCopies, category, branch);
        this.issn = issn;
        this.issueNumber = issueNumber;
        this.periodicity = periodicity;
    }

    // getter + setter
    public String getIssn() {
        return issn;
    }
    public void setIssn(String issn) {
        this.issn = issn;
    }
    public Integer getIssueNumber() {
        return issueNumber;
    }
    public void setIssueNumber(Integer issueNumber) {
        this.issueNumber = issueNumber;
    }
    public Periodicity getPeriodicity() {
        return periodicity;
    }
    public void setPeriodicity(Periodicity periodicity) {
        this.periodicity = periodicity;
    }
}