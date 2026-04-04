package com.etoxto.orderprocessor.service;

import com.etoxto.dto.OrderResponse;
import com.etoxto.kafka.OrderCreatedEvent;
import com.etoxto.orderprocessor.entity.OrderEntity;
import com.etoxto.orderprocessor.mapper.OrderMapper;
import com.etoxto.orderprocessor.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Cacheable(value = "orders", key = "#orderId")
    public OrderResponse getOrderById(UUID orderId) {
        OrderEntity orderEntity = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        return orderMapper.toOrderResponse(orderEntity);
    }

    public void saveOrder(OrderCreatedEvent orderCreatedEvent) {
        log.info("Start saving order to database: kafkaId={}, customerId={}",
                orderCreatedEvent.getKafkaId(),
                orderCreatedEvent.getCustomerId());

        OrderEntity orderEntity = orderMapper.toOrderEntity(orderCreatedEvent);

        log.debug("Order event mapped to entity: kafkaId={}, customerId={}, deliveryAddress={}",
                orderCreatedEvent.getKafkaId(),
                orderEntity.getCustomerId(),
                orderEntity.getDeliveryAddress());

        OrderEntity savedOrder = orderRepository.save(orderEntity);

        log.info("Order saved to database successfully: orderId={}, kafkaId={}, customerId={}",
                savedOrder.getId(), orderCreatedEvent.getKafkaId(), savedOrder.getCustomerId());
    }
}
