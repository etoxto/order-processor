package com.etoxto.orderprocessor.service;

import com.etoxto.dto.EventType;
import com.etoxto.orderprocessor.entity.OrderDocumentRequest;
import com.etoxto.dto.DocumentStatus;
import com.etoxto.orderprocessor.entity.OrderDocument;
import com.etoxto.orderprocessor.entity.OrderDocumentEvent;
import com.etoxto.orderprocessor.mapper.OrderDocumentMapper;
import com.etoxto.orderprocessor.repository.OrderMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderDocumentService {

    private final OrderDocumentMapper orderDocumentMapper;
    private final OrderMongoRepository orderMongoRepository;
    private final OrderDocumentEventService orderDocumentEventService;

    public OrderDocument addDocument(OrderDocumentRequest orderDocumentRequest) {
        LocalDateTime now = LocalDateTime.now();

        OrderDocument orderDocument = orderDocumentMapper.toOrderDocument(orderDocumentRequest);
        orderDocument.setStatus(DocumentStatus.NEW);
        orderDocument.setReceivedAt(now);
        orderDocument.setUpdatedAt(now);

        long start = System.currentTimeMillis();
        try {
            long duration = System.currentTimeMillis() - start;

            OrderDocument saveOrderDocument = orderMongoRepository.save(orderDocument);
            OrderDocumentEvent event = new OrderDocumentEvent();
            event.setDocId(saveOrderDocument.getId());
            event.setEventType(EventType.REQUEST_RECEIVED);
            event.setStatus(saveOrderDocument.getStatus());
            event.setProcessingMs(duration);
            event.setHttpStatus(200);
            event.setErrorType(null);

            orderDocumentEventService.writeRequestAsync(event);

            return saveOrderDocument;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - start;

            OrderDocumentEvent event = new OrderDocumentEvent();
            event.setDocId(orderDocument.getId());
            event.setEventType(EventType.REQUEST_FAILED);
            event.setStatus(null);
            event.setProcessingMs(duration);
            event.setHttpStatus(500);
            event.setErrorType(e.getClass().getSimpleName());

            orderDocumentEventService.writeRequestAsync(event);

            throw e;
        }
    }
}
