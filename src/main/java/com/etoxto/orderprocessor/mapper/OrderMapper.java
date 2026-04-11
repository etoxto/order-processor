package com.etoxto.orderprocessor.mapper;

import com.etoxto.dto.OrderResponse;
import com.etoxto.kafka.OrderCreatedEvent;
import com.etoxto.orderprocessor.entity.OrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    OrderEntity toOrderEntity(OrderCreatedEvent orderCreatedEvent);

    OrderResponse toOrderResponse(OrderEntity orderEntity);
}
