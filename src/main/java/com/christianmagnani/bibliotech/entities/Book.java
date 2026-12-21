package com.christianmagnani.bibliotech.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
public class Book extends Media {

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(name = "page_count")
    private Integer pageCount;

    @Column(length = 100)
    private String publisher;

    @Override
    public String getMediaType() {
        return "BOOK";
    }

    public Book() {
    }

    public Book(String title, 
                Integer publicationYear, 
                String description,
                String language, 
                int totalCopies, 
                Category category, 
                Branch branch,
                String isbn, 
                Integer pageCount, 
                String publisher) {
        super(title, publicationYear, description, language, totalCopies, category, branch);
        this.isbn = isbn;
        this.pageCount = pageCount;
        this.publisher = publisher;
    }


    public String getIsbn() {
        return isbn;
    }
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    public Integer getPageCount() {
        return pageCount;
    }
    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }
    public String getPublisher() {
        return publisher;
    }
    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }
}