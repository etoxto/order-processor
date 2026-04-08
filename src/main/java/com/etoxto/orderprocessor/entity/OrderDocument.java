package com.etoxto.orderprocessor.entity;

import com.etoxto.dto.DocumentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document("orders")
public class OrderDocument {
    @Id
    private Long id;
    private String body;
    private List<String> links;
    private DocumentStatus status;
    private LocalDateTime receivedAt;
    private LocalDateTime updatedAt;
}
