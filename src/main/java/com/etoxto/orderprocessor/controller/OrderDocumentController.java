package com.etoxto.orderprocessor.controller;

import com.etoxto.dto.OrderDocumentRequest;
import com.etoxto.orderprocessor.service.OrderDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
public class OrderDocumentController {

    private final OrderDocumentService orderDocumentService;

    public ResponseEntity<Void> addDocument(@RequestBody OrderDocumentRequest orderDocumentRequest) {
        orderDocumentService.addDocument(orderDocumentRequest);
        return ResponseEntity.accepted().build();
    }
}
