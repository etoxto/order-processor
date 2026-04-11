package com.etoxto.orderprocessor.repository;

import com.etoxto.dto.DocumentStatus;
import com.etoxto.dto.EventType;
import com.etoxto.orderprocessor.entity.OrderDocumentEvent;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Qualifier;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderDocumentEventRepositoryImpl implements OrderDocumentEventRepository {

    private final JdbcClient jdbcClient;

    public OrderDocumentEventRepositoryImpl(@Qualifier("clickHouseJdbcClient") JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public void save(OrderDocumentEvent event) {
        jdbcClient.sql("""
                INSERT INTO order_document_events
                (
                    event_time,
                    doc_id,
                    event_type,
                    status,
                    processing_ms,
                    http_status,
                    error_type
                )
                VALUES
                (
                    :eventTime,
                    :docId,
                    :eventType,
                    :status,
                    :processingMs,
                    :httpStatus,
                    :errorType
                )
                """)
                .param("eventTime", event.getEventTime())
                .param("docId", event.getDocId())
                .param("eventType", event.getEventType() != null ? event.getEventType().name() : null)
                .param("status", event.getStatus() != null ? event.getStatus().name() : null)
                .param("processingMs", event.getProcessingMs())
                .param("httpStatus", event.getHttpStatus())
                .param("errorType", event.getErrorType())
                .update();
    }

    @Override
    public void saveBatch(List<OrderDocumentEvent> events) {
        for (OrderDocumentEvent event : events) {
            save(event);
        }
    }

    @Override
    public List<OrderDocumentEvent> findByDocId(Long docId) {
        return jdbcClient.sql("""
                SELECT
                    event_time,
                    doc_id,
                    event_type,
                    status,
                    processing_ms,
                    http_status,
                    error_type
                FROM order_document_events
                WHERE doc_id = :docId
                ORDER BY event_time DESC
                """)
                .param("docId", docId)
                .query(this::mapRow)
                .list();
    }

    private OrderDocumentEvent mapRow(ResultSet rs, int rowNum) throws SQLException {
        OrderDocumentEvent event = new OrderDocumentEvent();

        Timestamp eventTime = rs.getTimestamp("event_time");
        event.setEventTime(eventTime != null ? eventTime.toLocalDateTime() : null);

        long docId = rs.getLong("doc_id");
        event.setDocId(rs.wasNull() ? null : docId);

        String eventType = rs.getString("event_type");
        event.setEventType(eventType != null ? EventType.valueOf(eventType) : null);

        String status = rs.getString("status");
        event.setStatus(status != null ? DocumentStatus.valueOf(status) : null);

        event.setProcessingMs(rs.getLong("processing_ms"));
        event.setHttpStatus(rs.getInt("http_status"));
        event.setErrorType(rs.getString("error_type"));

        return event;
    }
}
