package com.andres.course.agy.springboot.springapi.app.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record InvoiceItemDto(
        Long id,
        @NotBlank(message = "La descripción del ítem es obligatoria")
        @Size(max = 255, message = "La descripción del ítem no puede superar los 255 caracteres")
        String description,
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        Integer quantity,
        @NotNull(message = "El precio unitario es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio unitario no puede ser negativo")
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
    public InvoiceItemDto(String description, Integer quantity, BigDecimal unitPrice) {
        this(null, description, quantity, unitPrice, null);
    }
}
