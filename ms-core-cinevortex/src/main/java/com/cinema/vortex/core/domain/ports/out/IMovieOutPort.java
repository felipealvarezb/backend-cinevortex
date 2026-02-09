package com.cinema.vortex.core.domain.ports.out;

import com.cinema.vortex.core.domain.model.MovieModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IMovieOutPort {
    Mono<MovieModel> save(MovieModel movie);
    Mono<MovieModel> findById(Long id);
    Flux<MovieModel> findAll();
    Flux<MovieModel> findByStatus(String status);
    Flux<MovieModel> findByTitleContainingOrGenreContaining(String title, String genre);
    Mono<Void> deleteById(Long id);
}