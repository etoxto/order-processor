package com.etoxto.orderprocessor.service;

import com.etoxto.dto.OrderDocumentRequest;
import com.etoxto.dto.DocumentStatus;
import com.etoxto.orderprocessor.entity.OrderDocument;
import com.etoxto.orderprocessor.mapper.OrderDocumentMapper;
import com.etoxto.orderprocessor.repository.OrderMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderDocumentService {

    private final OrderDocumentMapper orderDocumentMapper;
    private final OrderMongoRepository orderMongoRepository;

    public void addDocument(OrderDocumentRequest orderDocumentRequest) {

        OrderDocument orderDocument = orderDocumentMapper.toOrderDocument(orderDocumentRequest);
        orderDocument.setStatus(DocumentStatus.NEW);
        orderMongoRepository.save(orderDocument);
    }
}
