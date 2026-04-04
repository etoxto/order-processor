package com.etoxto.orderprocessor;

import com.etoxto.kafka.OrderCreatedEvent;
import com.etoxto.orderprocessor.entity.OrderEntity;
import com.etoxto.orderprocessor.mapper.OrderMapper;
import com.etoxto.orderprocessor.repository.OrderRepository;
import com.etoxto.orderprocessor.service.OrderService;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@Import({OrderService.class, OrderServiceTest.TestConfig.class})
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void saveOrderToDatabase_whenEventIsValid() {
        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setKafkaId(UUID.randomUUID());
        event.setCustomerId(123L);
        event.setDeliveryAddress("test");

        orderService.saveOrder(event);

        List<OrderEntity> orders = orderRepository.findAll();

        assertThat(orders).hasSize(1);

        OrderEntity savedOrder = orders.getFirst();
        assertThat(savedOrder.getId()).isNotNull();
        assertThat(savedOrder.getCustomerId()).isEqualTo(123L);
        assertThat(savedOrder.getDeliveryAddress()).isEqualTo("test");
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        OrderMapper orderMapper() {
            return Mappers.getMapper(OrderMapper.class);
        }

        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager();
        }
    }
}