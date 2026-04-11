package com.etoxto.orderprocessor;

import com.etoxto.dto.DocumentStatus;
import com.etoxto.dto.EventType;
import com.etoxto.orderprocessor.entity.OrderDocument;
import com.etoxto.orderprocessor.entity.OrderDocumentEvent;
import com.etoxto.orderprocessor.repository.OrderDocumentEventRepository;
import com.etoxto.orderprocessor.repository.OrderMongoRepository;
import com.etoxto.orderprocessor.service.OrderDocumentProcessingService;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;

class OrderDocumentProcessingConcurrencyIT extends OrderProcessorIntegrationTestSupport {

    @Autowired
    private OrderMongoRepository orderMongoRepository;

    @Autowired
    private OrderDocumentProcessingService processingService;

    @MockitoBean
    private OrderDocumentEventRepository orderDocumentEventRepository;

    @BeforeEach
    void setUp() {
        Awaitility.await()
                .atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> orderMongoRepository.deleteAll());

        List<OrderDocument> docs = new ArrayList<>();
        for (long i = 1; i <= 10; i++) {
            OrderDocument doc = new OrderDocument();
            doc.setId(i);
            doc.setBody("body-" + i);
            doc.setLinks(List.of("link-" + i));
            doc.setStatus(DocumentStatus.NEW);
            doc.setReceivedAt(LocalDateTime.now().minusSeconds(10).plusNanos(i));
            doc.setUpdatedAt(LocalDateTime.now().minusSeconds(10).plusNanos(i));
            docs.add(doc);
        }

        Awaitility.await()
                .atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> {
                    orderMongoRepository.saveAll(docs);
                    assertThat(orderMongoRepository.count()).isEqualTo(10);
                });
    }

    @Test
    void shouldProcessDocumentsWithoutDuplicatesUnderConcurrentPolling() throws Exception {
        int callers = 4;
        ExecutorService executor = Executors.newFixedThreadPool(callers);
        CountDownLatch ready = new CountDownLatch(callers);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < callers; i++) {
            futures.add(executor.submit(() -> {
                ready.countDown();
                start.await();
                processingService.pollAndProcess();
                return null;
            }));
        }

        ready.await(3, TimeUnit.SECONDS);
        start.countDown();

        for (Future<?> future : futures) {
            future.get(5, TimeUnit.SECONDS);
        }

        Awaitility.await()
                .atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> {
                    List<OrderDocument> all = orderMongoRepository.findAll();
                    assertThat(all).hasSize(10);
                    assertThat(all)
                            .extracting(OrderDocument::getStatus)
                            .containsOnly(DocumentStatus.PROCESSED);
                });

        ArgumentCaptor<OrderDocumentEvent> captor = ArgumentCaptor.forClass(OrderDocumentEvent.class);
        verify(orderDocumentEventRepository, atLeast(10)).save(captor.capture());

        Set<Long> processedDocIds = captor.getAllValues().stream()
                .filter(e -> e.getEventType() == EventType.STATUS_CHANGED)
                .filter(e -> e.getStatus() == DocumentStatus.PROCESSED)
                .map(OrderDocumentEvent::getDocId)
                .collect(java.util.stream.Collectors.toSet());

        assertThat(processedDocIds).hasSize(10);

        executor.shutdownNow();
    }
}