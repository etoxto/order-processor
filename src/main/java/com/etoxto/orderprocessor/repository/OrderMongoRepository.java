package com.etoxto.orderprocessor.repository;

import com.etoxto.orderprocessor.entity.OrderDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OrderMongoRepository extends MongoRepository<OrderDocument, Long>, OrderDocumentCustomRepository {
}
