package com.cinema.vortex.core.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieModel {
    private Long id;
    private String title;
    private String originalTitle;
    private String description;
    private String genre;
    private LocalDate releaseDate;
    private String director;
    private String rating;
    private String language;
    private String imageUrl;
    private MovieStatusEnum status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}