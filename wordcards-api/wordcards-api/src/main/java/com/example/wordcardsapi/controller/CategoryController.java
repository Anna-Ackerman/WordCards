package com.example.wordcardsapi.controller;

import com.example.wordcardsapi.dto.*;
import com.example.wordcardsapi.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getUserCategories(
            @RequestHeader("User-Id") Long userId) {
        try {
            List<CategoryResponse> categories = categoryService.getUserCategories(userId);
            return ResponseEntity.ok(ApiResponse.<List<CategoryResponse>>builder()
                    .success(true)
                    .data(categories)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<List<CategoryResponse>>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @RequestHeader("User-Id") Long userId,
            @RequestBody CategoryRequest request) {
        try {
            CategoryResponse category = categoryService.createCategory(userId, request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.<CategoryResponse>builder()
                            .success(true)
                            .data(category)
                            .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<CategoryResponse>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @RequestHeader("User-Id") Long userId,
            @PathVariable Long id,
            @RequestBody CategoryUpdateRequest request) {
        try {
            CategoryResponse category = categoryService.updateCategory(userId, id, request);
            return ResponseEntity.ok(ApiResponse.<CategoryResponse>builder()
                    .success(true)
                    .data(category)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<CategoryResponse>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @RequestHeader("User-Id") Long userId,
            @PathVariable Long id) {
        try {
            categoryService.deleteCategory(userId, id);
            return ResponseEntity.ok(ApiResponse.<Void>builder()
                    .success(true)
                    .message("Category deleted")
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Void>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }
}
