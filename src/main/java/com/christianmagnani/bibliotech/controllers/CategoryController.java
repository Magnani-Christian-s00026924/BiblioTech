package com.christianmagnani.bibliotech.controllers;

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

import com.christianmagnani.bibliotech.payloads.CategoryResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewCategoryDTO;
import com.christianmagnani.bibliotech.services.CategoryService;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public Page<CategoryResponseDTO> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        return categoryService.findAll(page, size, sortBy);
    }

    @GetMapping("/{categoryId}")
    public CategoryResponseDTO getById(@PathVariable UUID categoryId) {
        return categoryService.findByIdAsDTO(categoryId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public CategoryResponseDTO create(@RequestBody @Validated NewCategoryDTO body) {
        return categoryService.save(body);
    }

    @PutMapping("/{categoryId}")
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public CategoryResponseDTO update(@PathVariable UUID categoryId,
                                      @RequestBody @Validated NewCategoryDTO body) {
        return categoryService.update(categoryId, body);
    }

    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyAuthority('LIBRARIAN', 'ADMIN')")
    public void delete(@PathVariable UUID categoryId) {
        categoryService.delete(categoryId);
    }
}