--liquibase formatted sql

--changeset etoxto:001-create-request-events
CREATE TABLE IF NOT EXISTS admin.order_document_events
(
    event_time     DateTime64(3),
    doc_id         UInt64,
    event_type     LowCardinality(String),
    status         LowCardinality(String),
    processing_ms  Nullable(UInt64),
    http_status    Nullable(UInt16),
    error_type     Nullable(String)
)
ENGINE = MergeTree
ORDER BY (doc_id, event_time)