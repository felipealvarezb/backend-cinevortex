package com.cinema.vortex.core.infra.driver.rest.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateMovieRequest {
    @NotBlank(message = "Title is required")
    private String title;
    
    private String originalTitle;
    private String description;
    private String genre;
    private LocalDate releaseDate;
    private String director;
    private String rating;
    private String language;
    private String status;
}