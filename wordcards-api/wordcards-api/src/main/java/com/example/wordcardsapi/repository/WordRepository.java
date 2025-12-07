package com.example.wordcardsapi.repository;

import com.example.wordcardsapi.entity.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WordRepository extends JpaRepository<Word, Long> {
    List<Word> findByCategoryId(Long categoryId);
    List<Word> findByCategoryIdAndIsLearned(Long categoryId, Boolean isLearned);
    Optional<Word> findByIdAndCategoryId(Long id, Long categoryId);
    Long countByCategoryId(Long categoryId);
}
