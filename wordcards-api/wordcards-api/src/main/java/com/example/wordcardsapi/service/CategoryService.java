package com.example.wordcardsapi.service;

import com.example.wordcardsapi.dto.*;
import com.example.wordcardsapi.entity.Category;
import com.example.wordcardsapi.entity.User;
import com.example.wordcardsapi.repository.CategoryRepository;
import com.example.wordcardsapi.repository.UserRepository;
import com.example.wordcardsapi.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final WordRepository wordRepository;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getUserCategories(Long userId) {
        return categoryRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CategoryResponse createCategory(Long userId, CategoryRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));


        Category category = new Category(request.getName(), user);

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCategory(Long userId, Long categoryId, CategoryUpdateRequest request) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        category.setName(request.getName());
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(Long userId, Long categoryId) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        categoryRepository.delete(category);
    }

    private CategoryResponse toResponse(Category category) {
        int wordsCount = wordRepository.countByCategoryId(category.getId()).intValue();
        int learnedCount = wordRepository.findByCategoryIdAndIsLearned(category.getId(), true).size();
        int progress = wordsCount > 0 ? (learnedCount * 100) / wordsCount : 0;

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .wordsCount(wordsCount)
                .progress(progress)
                .createdAt(category.getCreatedAt().format(dateFormatter))
                .build();
    }
}