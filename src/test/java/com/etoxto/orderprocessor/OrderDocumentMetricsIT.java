package com.etoxto.orderprocessor;

import com.etoxto.orderprocessor.repository.OrderDocumentEventRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderDocumentMetricsIT extends OrderProcessorIntegrationTestSupport {

    @Autowired
    private MeterRegistry meterRegistry;

    @MockitoBean
    private OrderDocumentEventRepository orderDocumentEventRepository;

    @Test
    void shouldPublish4xxMetricForDocumentsEndpoint() throws Exception {
        mockMvc.perform(post("/documents")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 2001,
                                  "body": "",
                                  "links": []
                                }
                                """))
                .andExpect(status().isBadRequest());

        Awaitility.await()
                .atMost(Duration.ofSeconds(3))
                .untilAsserted(() -> {
                    double count = meterRegistry.get("order_document_http_error_responses_total")
                            .tags(
                                    "endpoint", "/documents",
                                    "method", "POST",
                                    "status", "400",
                                    "series", "4xx"
                            )
                            .counter()
                            .count();

                    assertThat(count).isGreaterThanOrEqualTo(1.0);
                });

        String prometheusBody = mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(prometheusBody).contains("order_document_http_error_responses_total");
        assertThat(prometheusBody).contains("endpoint=\"/documents\"");
        assertThat(prometheusBody).contains("method=\"POST\"");
        assertThat(prometheusBody).contains("series=\"4xx\"");
    }
}