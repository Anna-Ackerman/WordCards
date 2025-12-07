package com.example.wordcardsapi.service;

import com.example.wordcardsapi.dto.*;
import com.example.wordcardsapi.entity.Category;
import com.example.wordcardsapi.entity.Word;
import com.example.wordcardsapi.repository.CategoryRepository;
import com.example.wordcardsapi.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WordService {

    private final WordRepository wordRepository;
    private final CategoryRepository categoryRepository;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Transactional(readOnly = true)
    public List<WordResponse> getCategoryWords(Long userId, Long categoryId) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        return wordRepository.findByCategoryId(categoryId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<WordResponse> getLearnedWords(Long userId) {
        List<Category> categories = categoryRepository.findByUserId(userId);
        return categories.stream()
                .flatMap(category -> wordRepository.findByCategoryIdAndIsLearned(category.getId(), true).stream())
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public WordResponse createWord(Long userId, WordManualRequest request) {
        Category category = categoryRepository.findByIdAndUserId(request.getCategoryId(), userId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));


        Word word = new Word(
                request.getWord(),
                request.getTranslation(),
                request.getTranscription(),
                request.getImageUrl(),
                request.getAudioUrl(),
                category
        );

        return toResponse(wordRepository.save(word));
    }

    @Transactional
    public WordResponse updateWord(Long userId, Long wordId, WordUpdateRequest request) {
        Word word = wordRepository.findById(wordId)
                .orElseThrow(() -> new IllegalArgumentException("Word not found"));

        if (!word.getCategory().getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Word not found");
        }

        if (request.getTranslation() != null) {
            word.setTranslation(request.getTranslation());
        }
        if (request.getTranscription() != null) {
            word.setTranscription(request.getTranscription());
        }
        if (request.getImageUrl() != null) {
            word.setImageUrl(request.getImageUrl());
        }
        if (request.getIsLearned() != null) {
            word.setIsLearned(request.getIsLearned());
        }
        if (request.getProgress() != null) {
            word.setProgress(request.getProgress());
        }

        return toResponse(wordRepository.save(word));
    }

    @Transactional
    public void deleteWord(Long userId, Long wordId) {
        Word word = wordRepository.findById(wordId)
                .orElseThrow(() -> new IllegalArgumentException("Word not found"));

        if (!word.getCategory().getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Word not found");
        }

        wordRepository.delete(word);
    }

    private WordResponse toResponse(Word word) {
        return WordResponse.builder()
                .id(word.getId())
                .word(word.getWord())
                .translation(word.getTranslation())
                .transcription(word.getTranscription())
                .imageUrl(word.getImageUrl())
                .audioUrl(word.getAudioUrl())
                .isLearned(word.getIsLearned())
                .progress(word.getProgress())
                .categoryId(word.getCategory().getId())
                .createdAt(word.getCreatedAt().format(dateFormatter))
                .build();
    }
}
