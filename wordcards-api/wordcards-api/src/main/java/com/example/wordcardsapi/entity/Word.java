package com.example.wordcardsapi.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "words")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Word {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String word;

    @Column(nullable = false)
    private String translation;

    @Column
    private String transcription;

    @Column(length = 1000)
    private String imageUrl;

    @Column(length = 1000)
    private String audioUrl;

    @Column(nullable = false)
    private Boolean isLearned = false;

    @Column(nullable = false)
    private Integer progress = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @ToString.Exclude
    private Category category;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;


    public Word(String word, String translation, String transcription,
                String imageUrl, String audioUrl, Category category) {
        this.word = word;
        this.translation = translation;
        this.transcription = transcription;
        this.imageUrl = imageUrl;
        this.audioUrl = audioUrl;
        this.category = category;
        this.isLearned = false;
        this.progress = 0;
    }
}
