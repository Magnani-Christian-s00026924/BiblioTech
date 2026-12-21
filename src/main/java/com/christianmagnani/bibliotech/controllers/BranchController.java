package com.christianmagnani.bibliotech.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.access.prepost.PreAuthorize;

import com.christianmagnani.bibliotech.payloads.BranchResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewBranchDTO;
import com.christianmagnani.bibliotech.services.BranchService;

@RestController
@RequestMapping("/branches")
public class BranchController {

    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @GetMapping
    public Page<BranchResponseDTO> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        return branchService.findAll(page, size, sortBy);
    }

    @GetMapping("/by-city/{city}")
    public List<BranchResponseDTO> getByCity(@PathVariable String city) {
        return branchService.findByCity(city);
    }

    @GetMapping("/{branchId}")
    public BranchResponseDTO getById(@PathVariable UUID branchId) {
        return branchService.findByIdAsDTO(branchId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public BranchResponseDTO create(@RequestBody @Validated NewBranchDTO body) {
        return branchService.save(body);
    }

    @PutMapping("/{branchId}")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public BranchResponseDTO update(@PathVariable UUID branchId,
                                    @RequestBody @Validated NewBranchDTO body) {
        return branchService.update(branchId, body);
    }

    @DeleteMapping("/{branchId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public void delete(@PathVariable UUID branchId) {
        branchService.delete(branchId);
    }
}
