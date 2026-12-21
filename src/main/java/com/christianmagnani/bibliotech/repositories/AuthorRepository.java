package com.christianmagnani.bibliotech.repositories;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.christianmagnani.bibliotech.entities.Author;

@Repository
public interface AuthorRepository extends JpaRepository<Author, UUID> {

    Page<Author> findByLastNameContainingIgnoreCase(String lastName, Pageable pageable);

    Optional<Author> findByFirstNameIgnoreCaseAndLastNameIgnoreCase(String firstName,
                                                                    String lastName);
}