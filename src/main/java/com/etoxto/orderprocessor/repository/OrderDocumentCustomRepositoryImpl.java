package com.etoxto.orderprocessor.repository;

import com.etoxto.dto.DocumentStatus;
import com.etoxto.orderprocessor.entity.OrderDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderDocumentCustomRepositoryImpl implements OrderDocumentCustomRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public Optional<OrderDocument> claimNextNewDocument() {
        Query query = new Query();
        query.addCriteria(Criteria.where("status").is(DocumentStatus.NEW));
        query.with(Sort.by(Sort.Direction.ASC, "receivedAt"));
        query.limit(1);

        Update update = new Update()
                .set("status", DocumentStatus.PROCESSING)
                .set("processingStartedAt", LocalDateTime.now())
                .set("updatedAt", LocalDateTime.now());

        OrderDocument doc = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                OrderDocument.class
        );

        return Optional.ofNullable(doc);
    }
}
