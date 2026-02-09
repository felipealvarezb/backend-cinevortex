package com.cinema.vortex.core.infra.driven.r2dbc.adapter;

import com.cinema.vortex.core.domain.model.MovieModel;
import com.cinema.vortex.core.domain.ports.out.IMovieOutPort;
import com.cinema.vortex.core.infra.driven.r2dbc.mapper.IMovieEntityMapper;
import com.cinema.vortex.core.infra.driven.r2dbc.repository.IMovieEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class MovieRepositoryAdapter implements IMovieOutPort {

    private final IMovieEntityRepository repository;
    private final IMovieEntityMapper mapper;

    @Override
    public Mono<MovieModel> save(MovieModel movie) {
        return Mono.just(movie)
                .map(mapper::toEntity)
                .flatMap(repository::save)
                .map(mapper::toModel);
    }

    @Override
    public Mono<MovieModel> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toModel);
    }

    @Override
    public Flux<MovieModel> findAll() {
        return repository.findAll()
                .map(mapper::toModel);
    }

    @Override
    public Flux<MovieModel> findByStatus(String status) {
        return repository.findByStatus(status)
                .map(mapper::toModel);
    }

    @Override
    public Flux<MovieModel> findByTitleContainingOrGenreContaining(String title, String genre) {
        return repository.findByTitleContainingIgnoreCaseOrGenreContainingIgnoreCase(title, genre)
                .map(mapper::toModel);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return repository.deleteById(id);
    }
}