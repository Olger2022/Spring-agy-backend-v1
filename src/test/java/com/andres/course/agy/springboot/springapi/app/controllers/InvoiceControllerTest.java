package com.andres.course.agy.springboot.springapi.app.controllers;

import com.andres.course.agy.springboot.springapi.app.dto.InvoiceDto;
import com.andres.course.agy.springboot.springapi.app.dto.InvoiceItemDto;
import com.andres.course.agy.springboot.springapi.app.exceptions.CustomerNotFoundException;
import com.andres.course.agy.springboot.springapi.app.exceptions.GlobalExceptionHandler;
import com.andres.course.agy.springboot.springapi.app.exceptions.InvoiceNumberAlreadyExistsException;
import com.andres.course.agy.springboot.springapi.app.models.InvoiceStatus;
import com.andres.course.agy.springboot.springapi.app.services.InvoiceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InvoiceController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class InvoiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InvoiceService invoiceService;

    @MockitoBean
    private com.andres.course.agy.springboot.springapi.app.security.JwtService jwtService;

    @MockitoBean
    private com.andres.course.agy.springboot.springapi.app.security.JwtCookieUtil jwtCookieUtil;

    @MockitoBean
    private org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

    private InvoiceDto sampleInvoice() {
        return new InvoiceDto(
                1L,
                1L,
                "Andrés Guzmán",
                "INV-2026-0001",
                "Servicios de desarrollo",
                new BigDecimal("500.00"),
                InvoiceStatus.PENDING,
                OffsetDateTime.parse("2026-12-14T18:00:00Z"),
                List.of(new InvoiceItemDto(10L, "Desarrollo API", 2, new BigDecimal("250.00"), new BigDecimal("500.00")))
        );
    }

    @Test
    void testFindByCustomerId() throws Exception {
        when(invoiceService.findByCustomerId(1L)).thenReturn(List.of(sampleInvoice()));

        mockMvc.perform(get("/api/customers/{customerId}/invoices", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].invoiceNumber").value("INV-2026-0001"))
                .andExpect(jsonPath("$[0].total").value(500.00))
                .andExpect(jsonPath("$[0].items[0].description").value("Desarrollo API"));
    }

    @Test
    void testFindByCustomerIdNotFound() throws Exception {
        when(invoiceService.findByCustomerId(99L))
                .thenThrow(new CustomerNotFoundException("Cliente no encontrado con id: 99"));

        mockMvc.perform(get("/api/customers/{customerId}/invoices", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void testFindByIdNotFound() throws Exception {
        when(invoiceService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/invoices/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Factura no encontrada con id: 99"));
    }

    @Test
    void testCreateForCustomerValid() throws Exception {
        when(invoiceService.saveForCustomer(eq(1L), any(InvoiceDto.class))).thenReturn(sampleInvoice());

        String json = """
                {
                    "invoiceNumber": "INV-2026-0001",
                    "description": "Servicios de desarrollo",
                    "status": "PENDING",
                    "items": [
                        {
                            "description": "Desarrollo API",
                            "quantity": 2,
                            "unitPrice": 250.00
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/customers/{customerId}/invoices", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.total").value(500.00));
    }

    @Test
    void testCreateWithoutItemsFailsValidation() throws Exception {
        String invalidJson = """
                {
                    "customerId": 1,
                    "invoiceNumber": "",
                    "items": []
                }
                """;

        mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.invoiceNumber").exists())
                .andExpect(jsonPath("$.errors.items").exists());
    }

    @Test
    void testCreateDuplicateInvoiceNumberReturns400() throws Exception {
        when(invoiceService.save(any(InvoiceDto.class)))
                .thenThrow(new InvoiceNumberAlreadyExistsException("El número de factura 'INV-2026-0001' ya está en uso"));

        String json = """
                {
                    "customerId": 1,
                    "invoiceNumber": "INV-2026-0001",
                    "items": [
                        {"description": "Servicio", "quantity": 1, "unitPrice": 100.00}
                    ]
                }
                """;

        mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El número de factura 'INV-2026-0001' ya está en uso"));
    }

    @Test
    void testUpdateValid() throws Exception {
        when(invoiceService.update(eq(1L), any(InvoiceDto.class))).thenReturn(Optional.of(sampleInvoice()));

        String json = """
                {
                    "customerId": 1,
                    "invoiceNumber": "INV-2026-0001",
                    "description": "Actualizada",
                    "status": "PAID",
                    "items": [
                        {"description": "Desarrollo API", "quantity": 2, "unitPrice": 250.00}
                    ]
                }
                """;

        mockMvc.perform(put("/api/invoices/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testDeleteValid() throws Exception {
        when(invoiceService.delete(1L)).thenReturn(Optional.of(sampleInvoice()));

        mockMvc.perform(delete("/api/invoices/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
}
