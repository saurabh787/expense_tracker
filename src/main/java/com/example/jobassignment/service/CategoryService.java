package com.example.jobassignment.service;

import com.example.jobassignment.dto.request.CategoryRequestDto;
import com.example.jobassignment.dto.response.CategoryResponseDto;
import java.util.List;

public interface CategoryService {

    CategoryResponseDto createCategory(CategoryRequestDto requestDto);

    List<CategoryResponseDto> getAllCategories();

    CategoryResponseDto updateCategory(Long id, CategoryRequestDto requestDto);

    void deleteCategory(Long id);
}
