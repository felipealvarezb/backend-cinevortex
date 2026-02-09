package com.cinema.vortex.core.infra.driven.r2dbc.mapper;

import com.cinema.vortex.core.domain.model.MovieModel;
import com.cinema.vortex.core.infra.driven.r2dbc.entity.MovieEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IMovieEntityMapper {
    MovieModel toModel(MovieEntity entity);
    MovieEntity toEntity(MovieModel model);
}