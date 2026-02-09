package com.cinema.vortex.core.infra.driven.r2dbc.entity;

import com.cinema.vortex.core.domain.model.MovieStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("movies")
public class MovieEntity {
    @Id
    private Long id;
    
    @Column("title")
    private String title;
    
    @Column("original_title")
    private String originalTitle;
    
    @Column("description")
    private String description;
    
    @Column("genre")
    private String genre;
    
    @Column("release_date")
    private LocalDate releaseDate;
    
    @Column("director")
    private String director;
    
    @Column("rating")
    private String rating;
    
    @Column("language")
    private String language;
    
    @Column("image_url")
    private String imageUrl;
    
    @Column("status")
    private MovieStatusEnum status;
    
    @Column("created_at")
    private LocalDateTime createdAt;
    
    @Column("updated_at")
    private LocalDateTime updatedAt;
}