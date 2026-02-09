package com.cinema.vortex.core.infra.driven.r2dbc.mapper;

import com.cinema.vortex.core.domain.model.TicketModel;
import com.cinema.vortex.core.infra.driven.r2dbc.entity.TicketEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ITicketEntityMapper {
    TicketModel toModel(TicketEntity entity);
    TicketEntity toEntity(TicketModel model);
}