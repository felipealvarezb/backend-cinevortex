package com.cinema.vortex.core.infra.driver.rest.controller;

import com.cinema.vortex.core.domain.ports.in.IMovieInPort;
import com.cinema.vortex.core.infra.driven.aws.S3Service;
import com.cinema.vortex.core.infra.driver.rest.dto.request.CreateMovieRequest;
import com.cinema.vortex.core.infra.driver.rest.dto.response.MovieResponse;
import com.cinema.vortex.core.infra.driver.rest.mapper.IMovieRestMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
@Log4j2
public class MovieController {

    private final IMovieInPort movieInPort;
    private final IMovieRestMapper mapper;
    private final S3Service s3Service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<MovieResponse>> createMovie(
            @RequestPart("movie") @Valid CreateMovieRequest request,
            @RequestPart("image") FilePart image) {
        
        return validateImage(image)
                .flatMap(valid -> {
                    var movieModel = mapper.toModel(request);
                    
                    return movieInPort.createMovie(movieModel)
                            .flatMap(savedMovie -> 
                                s3Service.uploadFile(image, savedMovie.getId())
                                    .flatMap(imageUrl -> {
                                        savedMovie.setImageUrl(imageUrl);
                                        return movieInPort.updateMovie(savedMovie);
                                    })
                            )
                            .map(mapper::toResponse)
                            .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
                })
                .onErrorResume(e -> {
                    log.error("Error creating movie", e);
                    return Mono.just(ResponseEntity.badRequest().build());
                });
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<MovieResponse>> getMovieById(@PathVariable Long id) {
        return movieInPort.getMovieById(id)
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Flux<MovieResponse> getAllMovies(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String genre) {
        
        if (status != null) {
            return movieInPort.getMoviesByStatus(status)
                    .map(mapper::toResponse);
        }
        
        if (title != null || genre != null) {
            return movieInPort.searchMovies(title, genre)
                    .map(mapper::toResponse);
        }
        
        return movieInPort.getAllMovies()
                .map(mapper::toResponse);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<MovieResponse>> updateMovie(
            @PathVariable Long id,
            @RequestPart("movie") @Valid CreateMovieRequest request,
            @RequestPart(value = "image", required = false) FilePart image) {
        
        var movieModel = mapper.toModel(request);
        movieModel.setId(id);
        
        return movieInPort.getMovieById(id)
                .flatMap(existingMovie -> {
                    if (image != null) {
                        return validateImage(image)
                                .flatMap(valid -> {
                                    String oldImageUrl = existingMovie.getImageUrl();
                                    
                                    return s3Service.uploadFile(image, id)
                                            .flatMap(newImageUrl -> {
                                                movieModel.setImageUrl(newImageUrl);
                                                
                                                return movieInPort.updateMovie(movieModel)
                                                        .flatMap(updated -> {
                                                            if (oldImageUrl != null && !oldImageUrl.isEmpty()) {
                                                                return s3Service.deleteFile(oldImageUrl)
                                                                        .thenReturn(updated);
                                                            }
                                                            return Mono.just(updated);
                                                        });
                                            });
                                });
                    } else {
                        movieModel.setImageUrl(existingMovie.getImageUrl());
                        return movieInPort.updateMovie(movieModel);
                    }
                })
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build())
                .onErrorResume(e -> {
                    log.error("Error updating movie", e);
                    return Mono.just(ResponseEntity.badRequest().build());
                });
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deactivateMovie(@PathVariable Long id) {
        return movieInPort.deactivateMovie(id)
                .then(Mono.just(ResponseEntity.ok().<Void>build()));
    }

    private Mono<Boolean> validateImage(FilePart filePart) {
        String filename = filePart.filename().toLowerCase();
        
        if (!filename.endsWith(".jpg") && !filename.endsWith(".jpeg") && 
            !filename.endsWith(".png") && !filename.endsWith(".webp")) {
            return Mono.error(new IllegalArgumentException("Invalid image format. Only jpg, jpeg, png, webp allowed"));
        }
        
        return Mono.just(true);
    }
}