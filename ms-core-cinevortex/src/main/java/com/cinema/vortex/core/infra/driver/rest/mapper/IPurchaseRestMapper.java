package com.cinema.vortex.core.infra.driver.rest.mapper;

import com.cinema.vortex.core.domain.model.PurchaseModel;
import com.cinema.vortex.core.infra.driver.rest.dto.request.CreatePurchaseRequest;
import com.cinema.vortex.core.infra.driver.rest.dto.response.PurchaseResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IPurchaseRestMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "purchaseDate", ignore = true)
    @Mapping(target = "unitPrice", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    PurchaseModel toModel(CreatePurchaseRequest request);
    
    PurchaseResponse toResponse(PurchaseModel model);
}