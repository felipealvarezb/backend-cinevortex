package com.cinema.vortex.core.infra.driven.r2dbc.repository;

import com.cinema.vortex.core.infra.driven.r2dbc.entity.MovieEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface IMovieEntityRepository extends ReactiveCrudRepository<MovieEntity, Long> {
    Flux<MovieEntity> findByStatus(String status);
    Flux<MovieEntity> findByTitleContainingIgnoreCaseOrGenreContainingIgnoreCase(String title, String genre);
}