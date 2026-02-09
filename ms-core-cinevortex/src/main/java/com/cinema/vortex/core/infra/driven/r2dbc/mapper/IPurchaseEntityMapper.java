package com.cinema.vortex.core.infra.driven.r2dbc.mapper;

import com.cinema.vortex.core.domain.model.PurchaseModel;
import com.cinema.vortex.core.infra.driven.r2dbc.entity.PurchaseEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IPurchaseEntityMapper {
    PurchaseModel toModel(PurchaseEntity entity);
    PurchaseEntity toEntity(PurchaseModel model);
}