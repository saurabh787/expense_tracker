package com.example.jobassignment.service.impl;

import com.example.jobassignment.dto.request.CategoryRequestDto;
import com.example.jobassignment.dto.response.CategoryResponseDto;
import com.example.jobassignment.entity.Category;
import com.example.jobassignment.exception.BadRequestException;
import com.example.jobassignment.exception.DuplicateCategoryException;
import com.example.jobassignment.exception.ResourceNotFoundException;
import com.example.jobassignment.repository.CategoryRepository;
import com.example.jobassignment.repository.ExpenseRepository;
import com.example.jobassignment.service.CategoryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;

    @Override
    public CategoryResponseDto createCategory(CategoryRequestDto requestDto) {
        String normalizedName = normalizeName(requestDto.name());
        validateDuplicateCategory(normalizedName, null);

        Category savedCategory = categoryRepository.save(Category.builder()
                .name(normalizedName)
                .build());
        return toCategoryResponse(savedCategory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponseDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toCategoryResponse)
                .toList();
    }

    @Override
    public CategoryResponseDto updateCategory(Long id, CategoryRequestDto requestDto) {
        Category category = getCategoryById(id);
        String normalizedName = normalizeName(requestDto.name());
        validateDuplicateCategory(normalizedName, id);

        category.setName(normalizedName);
        return toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = getCategoryById(id);
        if (expenseRepository.existsByCategoryId(id)) {
            throw new BadRequestException("Category cannot be deleted because it is used by existing expenses");
        }
        categoryRepository.delete(category);
    }

    private Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private void validateDuplicateCategory(String name, Long currentId) {
        boolean exists = currentId == null
                ? categoryRepository.existsByNameIgnoreCase(name)
                : categoryRepository.existsByNameIgnoreCaseAndIdNot(name, currentId);
        if (exists) {
            throw new DuplicateCategoryException("Category already exists with name: " + name);
        }
    }

    private String normalizeName(String name) {
        return name.trim();
    }

    private CategoryResponseDto toCategoryResponse(Category category) {
        return CategoryResponseDto.builder()
                .id(category.getId())
                .name(category.getName())
                .build();
    }
}
