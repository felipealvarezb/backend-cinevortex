package com.cinema.vortex.core.infra.driver.rest.mapper;

import com.cinema.vortex.core.domain.model.TicketModel;
import com.cinema.vortex.core.infra.driver.rest.dto.response.TicketResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ITicketRestMapper {
    TicketResponse toResponse(TicketModel model);
}
