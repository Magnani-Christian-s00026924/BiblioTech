package com.christianmagnani.bibliotech.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.christianmagnani.bibliotech.entities.Category;
import com.christianmagnani.bibliotech.exceptions.BadRequestException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.payloads.CategoryResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewCategoryDTO;
import com.christianmagnani.bibliotech.repositories.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Page<CategoryResponseDTO> findAll(int page, int size, String sortBy) {
        if (size > 50) size = 50;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return categoryRepository.findAll(pageable).map(this::toDTO);
    }

    // per uso INTERNO degli altri service: restituisce l'entità
    public Category findById(UUID categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException(categoryId));
    }

    // per il controller: restituisce il DTO
    public CategoryResponseDTO findByIdAsDTO(UUID categoryId) {
        return toDTO(findById(categoryId));
    }

    public CategoryResponseDTO save(NewCategoryDTO body) {
        if (categoryRepository.existsByNameIgnoreCase(body.name()))
            throw new BadRequestException("Esiste già una categoria chiamata '" + body.name() + "'");

        Category created = new Category(body.name(), body.description());
        return toDTO(categoryRepository.save(created));
    }

    public CategoryResponseDTO update(UUID categoryId, NewCategoryDTO body) {
        Category found = findById(categoryId);

        if (!found.getName().equalsIgnoreCase(body.name())
                && categoryRepository.existsByNameIgnoreCase(body.name()))
            throw new BadRequestException("Esiste già una categoria chiamata '" + body.name() + "'");

        found.setName(body.name());
        found.setDescription(body.description());
        return toDTO(categoryRepository.save(found));
    }

    public void delete(UUID categoryId) {
        categoryRepository.delete(findById(categoryId));
    }

    private CategoryResponseDTO toDTO(Category category) {
        return new CategoryResponseDTO(category.getId(), category.getName(),
                                       category.getDescription());
    }
}