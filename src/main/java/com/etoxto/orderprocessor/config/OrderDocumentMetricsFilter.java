package com.etoxto.orderprocessor.config;

import com.etoxto.orderprocessor.service.AsyncOrderDocumentMetricsPublisher;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OrderDocumentMetricsFilter extends OncePerRequestFilter {

    private final AsyncOrderDocumentMetricsPublisher asyncOrderDocumentMetricsPublisher;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        try {
            filterChain.doFilter(request, response);
        } finally {
            boolean targetEndpoint =
                    "POST".equalsIgnoreCase(request.getMethod())
                            && "/documents".equals(request.getRequestURI());

            int status = response.getStatus();

            if (targetEndpoint && status >= 400) {
                asyncOrderDocumentMetricsPublisher.publishErrorResponseMetric(status);
            }
        }
    }
}
