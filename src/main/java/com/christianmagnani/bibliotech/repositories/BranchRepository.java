package com.christianmagnani.bibliotech.repositories;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.christianmagnani.bibliotech.entities.Branch;

@Repository
public interface BranchRepository extends JpaRepository<Branch, UUID> {

    boolean existsByNameIgnoreCase(String name);

    List<Branch> findByAddress_CityIgnoreCase(String city);
}