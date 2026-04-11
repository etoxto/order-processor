package com.etoxto.orderprocessor.repository;

import com.etoxto.orderprocessor.entity.OrderDocumentEvent;

import java.util.List;
import java.util.Optional;

public interface OrderDocumentEventRepository {
    void save(OrderDocumentEvent event);

    void saveBatch(List<OrderDocumentEvent> events);

    List<OrderDocumentEvent> findByDocId(Long id);
}
