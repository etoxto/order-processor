package com.etoxto.orderprocessor.mapper;

import com.etoxto.dto.OrderResponse;
import com.etoxto.kafka.OrderCreatedEvent;
import com.etoxto.orderprocessor.entity.OrderEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderEntity toOrderEntity(OrderCreatedEvent orderCreatedEvent);

    OrderResponse toOrderResponse(OrderEntity orderEntity);
}
