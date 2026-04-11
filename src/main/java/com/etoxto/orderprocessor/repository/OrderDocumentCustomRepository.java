package com.etoxto.orderprocessor.repository;

import com.etoxto.orderprocessor.entity.OrderDocument;

import java.util.Optional;

public interface OrderDocumentCustomRepository {

    Optional<OrderDocument> claimNextNewDocument();
}
