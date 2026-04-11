package com.etoxto.orderprocessor.service;

import com.etoxto.orderprocessor.entity.OrderDocumentEvent;
import com.etoxto.orderprocessor.repository.OrderDocumentEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderDocumentEventService {

    private final OrderDocumentEventRepository repository;

    @Async("clickhouseExecutor")
    public void writeRequestAsync(OrderDocumentEvent event) {
        try {
            event.setEventTime(LocalDateTime.now());

            repository.save(event);
        } catch (Exception e) {
            log.error("Failed to write {} to ClickHouse for docId={}",event.getEventType(), event.getDocId(), e);
        }
    }
}
