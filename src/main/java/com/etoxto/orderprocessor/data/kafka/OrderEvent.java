package com.etoxto.orderprocessor.data.kafka;

import lombok.Data;

import java.util.UUID;

@Data
public class OrderEvent {
    private final UUID kafkaId;
    private final Long customerId;
    private final String deliveryAddress;
}
