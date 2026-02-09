package com.cinema.vortex.core.infra.driver.rest.mapper;

import com.cinema.vortex.core.domain.model.MovieModel;
import com.cinema.vortex.core.domain.model.MovieStatusEnum;
import com.cinema.vortex.core.infra.driver.rest.dto.request.CreateMovieRequest;
import com.cinema.vortex.core.infra.driver.rest.dto.response.MovieResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IMovieRestMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "status", expression = "java(mapStatus(request.getStatus()))")
    MovieModel toModel(CreateMovieRequest request);
    
    MovieResponse toResponse(MovieModel model);
    
    default MovieStatusEnum mapStatus(String status) {
        if (status == null) return MovieStatusEnum.ACTIVE;
        return MovieStatusEnum.valueOf(status.toUpperCase());
    }
}