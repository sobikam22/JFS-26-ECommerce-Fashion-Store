package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.dto.CategoryRequestDTO;
import com.ecommerce.fashion_store.dto.CategoryResponseDTO;
import com.ecommerce.fashion_store.exception.DuplicateResourceException;
import com.ecommerce.fashion_store.exception.ResourceNotFoundException;
import com.ecommerce.fashion_store.model.Category;
import com.ecommerce.fashion_store.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public CategoryResponseDTO createCategory(CategoryRequestDTO request) {
        if (categoryRepository.findByName(request.name()).isPresent()) {
            throw new DuplicateResourceException("Category already exists: " + request.name());
        }

        Category parent = null;
        if (request.parentId() != null) {
            parent = categoryRepository.findById(request.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Parent category not found with ID: " + request.parentId()));
        }

        return toResponse(categoryRepository.save(new Category(request.name(), parent)));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    private CategoryResponseDTO toResponse(Category category) {
        Long parentId = category.getParent() == null ? null : category.getParent().getId();
        return new CategoryResponseDTO(category.getId(), category.getName(), parentId);
    }
}
