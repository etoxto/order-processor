package com.etoxto.orderprocessor.kafka;

import com.etoxto.orderprocessor.data.kafka.OrderEvent;
import com.etoxto.orderprocessor.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final OrderService orderService;

    @KafkaListener(topics = "${app.kafka.topics.order-created}", groupId = "${app.kafka.consumer.order-group-id}")
    public void consume(OrderEvent orderEvent) {
        orderService.saveOrder(orderEvent);
    }
}
