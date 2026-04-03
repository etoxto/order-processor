package com.etoxto.orderprocessor.data.entity;

import jakarta.persistence.Entity;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class OrderEntity {
    private UUID id;
    private Long customerId;
    private String deliveryAddress;
    private LocalDateTime createdAt;
}
