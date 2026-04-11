package com.etoxto.orderprocessor;

import com.etoxto.dto.DocumentStatus;
import com.etoxto.orderprocessor.entity.OrderDocument;
import com.etoxto.orderprocessor.repository.OrderDocumentEventRepository;
import com.etoxto.orderprocessor.repository.OrderMongoRepository;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderDocumentClickHouseFailureIT extends OrderProcessorIntegrationTestSupport {

    @Autowired
    private OrderMongoRepository orderMongoRepository;

    @MockitoBean
    private OrderDocumentEventRepository orderDocumentEventRepository;

    @BeforeEach
    void setUp() {
        orderMongoRepository.deleteAll();

        Mockito.doThrow(new RuntimeException("ClickHouse is down"))
                .when(orderDocumentEventRepository)
                .save(any());
    }

    @Test
    void shouldSaveDocumentEvenIfClickHouseWriteFails() throws Exception {
        mockMvc.perform(post("/documents")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 1001,
                                  "body": "hello",
                                  "links": ["a", "b"]
                                }
                                """))
                .andExpect(status().isOk());

        Awaitility.await()
                .atMost(Duration.ofSeconds(3))
                .untilAsserted(() -> {
                    Optional<OrderDocument> doc = orderMongoRepository.findById(1001L);
                    assertThat(doc).isPresent();
                    assertThat(doc.get().getStatus()).isEqualTo(DocumentStatus.NEW);
                });

        Mockito.verify(orderDocumentEventRepository, timeout(3000).atLeastOnce()).save(any());
    }
}