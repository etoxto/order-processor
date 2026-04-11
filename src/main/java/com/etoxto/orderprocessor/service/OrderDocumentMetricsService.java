package com.etoxto.orderprocessor.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderDocumentMetricsService {

    private final MeterRegistry meterRegistry;

    public void incrementErrorResponse(int status) {
        String series = status >= 500 ? "5xx" : "4xx";

        Counter.builder("order_document_http_error_responses_total")
                .description("Count of 4xx/5xx responses for POST /documents")
                .tag("endpoint", "/documents")
                .tag("method", "POST")
                .tag("status", String.valueOf(status))
                .tag("series", series)
                .register(meterRegistry)
                .increment();
    }
}
