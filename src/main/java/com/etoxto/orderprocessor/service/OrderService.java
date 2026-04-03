package com.etoxto.orderprocessor.service;

import com.etoxto.orderprocessor.data.kafka.OrderEvent;
import com.etoxto.orderprocessor.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public void saveOrder(OrderEvent orderEvent) {}
}
