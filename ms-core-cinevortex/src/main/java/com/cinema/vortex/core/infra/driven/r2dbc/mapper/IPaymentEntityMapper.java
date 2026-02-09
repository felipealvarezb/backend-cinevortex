package com.cinema.vortex.core.infra.driven.r2dbc.mapper;

import com.cinema.vortex.core.domain.model.PaymentModel;
import com.cinema.vortex.core.infra.driven.r2dbc.entity.PaymentEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IPaymentEntityMapper {
    PaymentModel toModel(PaymentEntity entity);
    PaymentEntity toEntity(PaymentModel model);
}