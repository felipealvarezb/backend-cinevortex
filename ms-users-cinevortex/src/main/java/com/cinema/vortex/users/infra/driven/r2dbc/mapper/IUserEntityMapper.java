package com.cinema.vortex.users.infra.driven.r2dbc.mapper;

import com.cinema.vortex.users.domain.model.UserModel;
import com.cinema.vortex.users.infra.driven.r2dbc.entity.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IUserEntityMapper {
    UserModel toModel(UserEntity entity);
    UserEntity toEntity(UserModel model);
}