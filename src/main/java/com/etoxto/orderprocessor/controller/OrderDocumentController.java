package com.etoxto.orderprocessor.controller;

import com.etoxto.orderprocessor.entity.OrderDocumentRequest;
import com.etoxto.orderprocessor.service.OrderDocumentService;
import io.micrometer.core.annotation.Timed;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
public class OrderDocumentController {

    private final OrderDocumentService orderDocumentService;

    @PostMapping
    @Timed(value = "order.document.add.duration", description = "Execution time of addDocument")
    public ResponseEntity<Long> addDocument(@Valid @RequestBody OrderDocumentRequest orderDocumentRequest) {

        return ResponseEntity.ok(orderDocumentService.addDocument(orderDocumentRequest).getId());
    }
}
