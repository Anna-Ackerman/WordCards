package com.example.wordcardsapi.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WordUpdateRequest {
    private String translation;
    private String transcription;
    private String imageUrl;
    private Boolean isLearned;
    private Integer progress;
}
