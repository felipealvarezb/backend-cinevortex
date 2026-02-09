package com.cinema.vortex.users.infra.driver.rest.mapper;

import com.cinema.vortex.users.domain.model.UserModel;
import com.cinema.vortex.users.infra.driver.rest.dto.request.RegisterUserRequest;
import com.cinema.vortex.users.infra.driver.rest.dto.response.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IUserRestMapper {
    
    @Mapping(target = "passwordHash", source = "password")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    UserModel toModel(RegisterUserRequest request);
    
    UserResponse toResponse(UserModel model);
}