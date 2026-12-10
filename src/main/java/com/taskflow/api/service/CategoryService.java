package com.taskflow.api.service;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.exception.InvalidRequestException;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.model.Category;
import com.taskflow.api.repository.CategoryRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private static final String DUPLICATE_NAME = "Ya existe una categoría con ese nombre";

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll().stream().map(CategoryResponseDTO::fromEntity).toList();
    }

    @Transactional
    public CategoryResponseDTO createCategory(CategoryRequestDTO requestDTO) {
        validateCategory(requestDTO);
        if (categoryRepository.existsByNameIgnoreCase(requestDTO.name())) {
            throw new DuplicateResourceException(DUPLICATE_NAME);
        }
        return saveCategory(new Category(requestDTO.name(), requestDTO.description()));
    }

    @Transactional
    public CategoryResponseDTO updateCategory(Long id, CategoryRequestDTO requestDTO) {
        Category category = findCategory(id);
        validateCategory(requestDTO);
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(requestDTO.name(), id)) {
            throw new DuplicateResourceException(DUPLICATE_NAME);
        }
        category.setName(requestDTO.name());
        category.setDescription(requestDTO.description());
        return saveCategory(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        categoryRepository.delete(findCategory(id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una categoría con el ID indicado"));
    }

    private void validateCategory(CategoryRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new InvalidRequestException("El cuerpo de la solicitud es obligatorio");
        }
        if (requestDTO.name() == null || requestDTO.name().isBlank() || requestDTO.name().length() > 50) {
            throw new InvalidRequestException("El nombre es obligatorio y admite hasta 50 caracteres");
        }
        if (requestDTO.description() != null && requestDTO.description().length() > 255) {
            throw new InvalidRequestException("La descripción admite hasta 255 caracteres");
        }
    }

    private CategoryResponseDTO saveCategory(Category category) {
        try {
            return CategoryResponseDTO.fromEntity(categoryRepository.saveAndFlush(category));
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException violation
                    && violation.getKind() == ConstraintViolationException.ConstraintKind.UNIQUE) {
                throw new DuplicateResourceException(DUPLICATE_NAME);
            }
            throw exception;
        }
    }
}
