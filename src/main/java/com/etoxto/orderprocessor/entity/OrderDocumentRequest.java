package com.etoxto.orderprocessor.entity;

import jakarta.validation.constraints.NotBlank;import jakarta.validation.constraints.NotEmpty;import jakarta.validation.constraints.NotNull;import lombok.Data;

import java.util.List;

@Data
public class OrderDocumentRequest {
    @NotNull
    private Long id;
    @NotBlank
    private String body;
    @NotNull
    @NotEmpty
    private List<@NotBlank String> links;
}
