package com.example.wordcardsapi.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WordResponse {
    private Long id;
    private String word;
    private String translation;
    private String transcription;
    private String imageUrl;
    private String audioUrl;
    private Boolean isLearned;
    private Integer progress;
    private Long categoryId;
    private String createdAt;
}
