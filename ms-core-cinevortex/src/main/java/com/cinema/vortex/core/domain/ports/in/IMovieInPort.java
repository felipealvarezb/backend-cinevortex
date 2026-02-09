package com.cinema.vortex.core.domain.ports.in;

import com.cinema.vortex.core.domain.model.MovieModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IMovieInPort {
    Mono<MovieModel> createMovie(MovieModel movie);
    Mono<MovieModel> getMovieById(Long id);
    Flux<MovieModel> getAllMovies();
    Flux<MovieModel> getMoviesByStatus(String status);
    Flux<MovieModel> searchMovies(String title, String genre);
    Mono<MovieModel> updateMovie(MovieModel movie);
    Mono<Void> deactivateMovie(Long id);
}