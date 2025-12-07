package com.example.wordcardsapi.controller;

import com.example.wordcardsapi.dto.*;
import com.example.wordcardsapi.service.WordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/words")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class WordController {

    private final WordService wordService;

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<WordResponse>>> getCategoryWords(
            @RequestHeader("User-Id") Long userId,
            @PathVariable Long categoryId) {
        try {
            List<WordResponse> words = wordService.getCategoryWords(userId, categoryId);
            return ResponseEntity.ok(ApiResponse.<List<WordResponse>>builder()
                    .success(true)
                    .data(words)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<List<WordResponse>>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    @GetMapping("/learned")
    public ResponseEntity<ApiResponse<List<WordResponse>>> getLearnedWords(
            @RequestHeader("User-Id") Long userId) {
        try {
            List<WordResponse> words = wordService.getLearnedWords(userId);
            return ResponseEntity.ok(ApiResponse.<List<WordResponse>>builder()
                    .success(true)
                    .data(words)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<List<WordResponse>>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WordResponse>> createWord(
            @RequestHeader("User-Id") Long userId,
            @RequestBody WordManualRequest request) {
        try {
            WordResponse word = wordService.createWord(userId, request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.<WordResponse>builder()
                            .success(true)
                            .data(word)
                            .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<WordResponse>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WordResponse>> updateWord(
            @RequestHeader("User-Id") Long userId,
            @PathVariable Long id,
            @RequestBody WordUpdateRequest request) {
        try {
            WordResponse word = wordService.updateWord(userId, id, request);
            return ResponseEntity.ok(ApiResponse.<WordResponse>builder()
                    .success(true)
                    .data(word)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<WordResponse>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteWord(
            @RequestHeader("User-Id") Long userId,
            @PathVariable Long id) {
        try {
            wordService.deleteWord(userId, id);
            return ResponseEntity.ok(ApiResponse.<Void>builder()
                    .success(true)
                    .message("Word deleted")
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<Void>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build());
        }
    }
}
