package com.etoxto.orderprocessor.kafka;

import com.etoxto.kafka.OrderCreatedEvent;
import com.etoxto.orderprocessor.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final OrderService orderService;

    @KafkaListener(topics = "${app.kafka.topics.order-created}")
    public void consume(OrderCreatedEvent orderCreatedEvent) {
        log.info("Received order created event from Kafka: kafkaId={}, customerId={}",
                orderCreatedEvent.getKafkaId(),
                orderCreatedEvent.getCustomerId());

        try {
            orderService.saveOrder(orderCreatedEvent);
        } catch (Exception e) {
            log.error("Failed to process order created event: kafkaId={}, customerId={}, error={}",
                    orderCreatedEvent.getKafkaId(),
                    orderCreatedEvent.getCustomerId(),
                    e.getMessage(),
                    e);
            throw e;
        }
    }
}
