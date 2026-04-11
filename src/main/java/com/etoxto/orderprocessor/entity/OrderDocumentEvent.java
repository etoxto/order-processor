package com.etoxto.orderprocessor.entity;

import com.etoxto.dto.DocumentStatus;
import com.etoxto.dto.EventType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderDocumentEvent {
    private LocalDateTime eventTime;
    private Long docId;
    private EventType eventType;
    private DocumentStatus status;
    private Long processingMs;
    private Integer httpStatus;
    private String errorType;
}
