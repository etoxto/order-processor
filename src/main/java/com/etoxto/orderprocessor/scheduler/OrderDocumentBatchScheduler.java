package com.etoxto.orderprocessor.scheduler;

import com.etoxto.orderprocessor.service.OrderDocumentProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderDocumentBatchScheduler {

    private final OrderDocumentProcessingService orderDocumentProcessingService;

    @Scheduled(fixedDelay = 300000)
    public void process() {
        orderDocumentProcessingService.pollAndProcess();
    }
}
