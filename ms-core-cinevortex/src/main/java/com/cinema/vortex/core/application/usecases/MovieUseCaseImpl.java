package com.cinema.vortex.core.application.usecases;

import com.cinema.vortex.core.domain.model.MovieModel;
import com.cinema.vortex.core.domain.model.MovieStatusEnum;
import com.cinema.vortex.core.domain.ports.in.IMovieInPort;
import com.cinema.vortex.core.domain.ports.out.IMovieOutPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MovieUseCaseImpl implements IMovieInPort {

    private final IMovieOutPort movieOutPort;

    @Override
    public Mono<MovieModel> createMovie(MovieModel movie) {
        movie.setStatus(MovieStatusEnum.ACTIVE);
        movie.setCreatedAt(LocalDateTime.now());
        movie.setUpdatedAt(LocalDateTime.now());
        return movieOutPort.save(movie);
    }

    @Override
    public Mono<MovieModel> getMovieById(Long id) {
        return movieOutPort.findById(id);
    }

    @Override
    public Flux<MovieModel> getAllMovies() {
        return movieOutPort.findAll();
    }

    @Override
    public Flux<MovieModel> getMoviesByStatus(String status) {
        return movieOutPort.findByStatus(status);
    }

    @Override
    public Flux<MovieModel> searchMovies(String title, String genre) {
        if (title == null && genre == null) {
            return getAllMovies();
        }
        return movieOutPort.findByTitleContainingOrGenreContaining(
            title != null ? title : "", 
            genre != null ? genre : ""
        );
    }

    @Override
    public Mono<MovieModel> updateMovie(MovieModel movie) {
        return movieOutPort.findById(movie.getId())
                .flatMap(existingMovie -> {
                    movie.setCreatedAt(existingMovie.getCreatedAt());
                    movie.setUpdatedAt(LocalDateTime.now());
                    return movieOutPort.save(movie);
                });
    }

    @Override
    public Mono<Void> deactivateMovie(Long id) {
        return movieOutPort.findById(id)
                .flatMap(movie -> {
                    movie.setStatus(MovieStatusEnum.INACTIVE);
                    movie.setUpdatedAt(LocalDateTime.now());
                    return movieOutPort.save(movie);
                })
                .then();
    }
}