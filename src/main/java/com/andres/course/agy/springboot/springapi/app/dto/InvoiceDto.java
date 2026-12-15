package com.andres.course.agy.springboot.springapi.app.dto;

import com.andres.course.agy.springboot.springapi.app.models.InvoiceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record InvoiceDto(
        Long id,
        Long customerId,
        String customerName,
        @NotBlank(message = "El número de factura es obligatorio")
        @Size(max = 50, message = "El número de factura no puede superar los 50 caracteres")
        String invoiceNumber,
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        String description,
        BigDecimal total,
        InvoiceStatus status,
        OffsetDateTime issuedAt,
        @NotEmpty(message = "La factura debe tener al menos un ítem")
        @Valid
        List<InvoiceItemDto> items
) {
}
