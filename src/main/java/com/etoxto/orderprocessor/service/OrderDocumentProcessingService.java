package com.etoxto.orderprocessor.service;

import com.etoxto.dto.DocumentStatus;
import com.etoxto.dto.EventType;
import com.etoxto.orderprocessor.entity.OrderDocument;
import com.etoxto.orderprocessor.entity.OrderDocumentEvent;
import com.etoxto.orderprocessor.repository.OrderMongoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderDocumentProcessingService {

    private static final int BATCH_SIZE = 5;

    private final OrderMongoRepository repository;
    private final OrderDocumentEventService eventService;
    private final Executor batchExecutor;
    private final MongoTemplate mongoTemplate;

    public void pollAndProcess() {
        List<OrderDocument> batch = new ArrayList<>();

        for (int i = 0; i < BATCH_SIZE; i++) {
            repository.claimNextNewDocument().ifPresent(batch::add);
        }

        if (batch.isEmpty()) {
            return;
        }

        CompletableFuture.runAsync(() -> processBatch(batch), batchExecutor);
    }

    private void processBatch(List<OrderDocument> batch) {
        for (OrderDocument orderDocument : batch) {
            try {
                markAsProcessed(orderDocument);
            } catch (Exception e) {
                markAsFailed(orderDocument, e);
            }
        }
    }

    private void markAsProcessed(OrderDocument orderDocument) {
        Query query = new Query(Criteria.where("id").is(orderDocument.getId()).and("status").is(DocumentStatus.PROCESSING));
        Update update = new Update().set("status", DocumentStatus.PROCESSED).set("updatedAt", LocalDateTime.now()).set("processedAt", LocalDateTime.now());

        mongoTemplate.updateFirst(query, update, OrderDocument.class);

        OrderDocumentEvent event = new OrderDocumentEvent();
        event.setEventTime(LocalDateTime.now());
        event.setDocId(orderDocument.getId());
        event.setEventType(EventType.STATUS_CHANGED);
        event.setStatus(DocumentStatus.PROCESSED);
        event.setProcessingMs(null);
        event.setHttpStatus(null);
        event.setErrorType(null);

        eventService.writeRequestAsync(event);
    }

    private void markAsFailed(OrderDocument orderDocument, Exception e) {
        Query query = new Query(Criteria.where("id").is(orderDocument.getId()).and("status").is(DocumentStatus.PROCESSING));
        Update update = new Update().set("status", DocumentStatus.FAILED).set("updatedAt", LocalDateTime.now()).set("errorMessage", e.getMessage());

        mongoTemplate.updateFirst(query, update, OrderDocument.class);

        OrderDocumentEvent event = new OrderDocumentEvent();
        event.setEventTime(LocalDateTime.now());
        event.setDocId(orderDocument.getId());
        event.setEventType(EventType.STATUS_CHANGED);
        event.setStatus(DocumentStatus.FAILED);
        event.setProcessingMs(null);
        event.setHttpStatus(null);
        event.setErrorType(null);

        eventService.writeRequestAsync(event);
    }
}
