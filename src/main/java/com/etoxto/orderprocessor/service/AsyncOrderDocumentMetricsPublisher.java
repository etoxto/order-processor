package com.etoxto.orderprocessor.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AsyncOrderDocumentMetricsPublisher {

    private final OrderDocumentMetricsService orderDocumentMetricsService;

    @Async("metricsExecutor")
    public void publishErrorResponseMetric(int status) {
        orderDocumentMetricsService.incrementErrorResponse(status);
    }
}
