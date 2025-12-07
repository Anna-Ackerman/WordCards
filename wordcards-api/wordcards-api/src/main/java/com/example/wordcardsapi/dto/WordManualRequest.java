package com.example.wordcardsapi.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WordManualRequest {
    private String word;
    private String translation;
    private String transcription;
    private String imageUrl;
    private String audioUrl;
    private Long categoryId;
}
