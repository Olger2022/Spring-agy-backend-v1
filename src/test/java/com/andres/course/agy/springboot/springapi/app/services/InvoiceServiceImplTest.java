package com.andres.course.agy.springboot.springapi.app.services;

import com.andres.course.agy.springboot.springapi.app.dto.InvoiceDto;
import com.andres.course.agy.springboot.springapi.app.dto.InvoiceItemDto;
import com.andres.course.agy.springboot.springapi.app.exceptions.CustomerNotFoundException;
import com.andres.course.agy.springboot.springapi.app.exceptions.InvoiceNumberAlreadyExistsException;
import com.andres.course.agy.springboot.springapi.app.mappers.InvoiceMapper;
import com.andres.course.agy.springboot.springapi.app.models.Customer;
import com.andres.course.agy.springboot.springapi.app.models.Invoice;
import com.andres.course.agy.springboot.springapi.app.models.InvoiceItem;
import com.andres.course.agy.springboot.springapi.app.models.InvoiceStatus;
import com.andres.course.agy.springboot.springapi.app.repositories.CustomerRepository;
import com.andres.course.agy.springboot.springapi.app.repositories.InvoiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceImplTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private CustomerRepository customerRepository;

    private InvoiceMapper invoiceMapper;
    private InvoiceServiceImpl invoiceService;

    @BeforeEach
    void setUp() {
        invoiceMapper = new InvoiceMapper();
        invoiceService = new InvoiceServiceImpl(invoiceRepository, customerRepository, invoiceMapper);
    }

    @Test
    void testSaveForCustomerCalculatesTotalFromItems() {
        Customer customer = new Customer(1L, "Andrés", "Guzmán", "andres@example.com", "555-0101");
        InvoiceDto request = new InvoiceDto(
                null,
                null,
                null,
                "INV-2026-9001",
                "Factura de servicios",
                null,
                null,
                null,
                List.of(
                        new InvoiceItemDto("Servicio A", 2, new BigDecimal("150.00")),
                        new InvoiceItemDto("Servicio B", 1, new BigDecimal("75.50"))
                )
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(invoiceRepository.findByInvoiceNumber("INV-2026-9001")).thenReturn(Optional.empty());
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenAnswer(invocation -> {
            Invoice inv = invocation.getArgument(0);
            inv.setId(10L);
            return inv;
        });

        InvoiceDto result = invoiceService.saveForCustomer(1L, request);

        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals(1L, result.customerId());
        assertEquals("Andrés Guzmán", result.customerName());
        assertEquals(new BigDecimal("375.50"), result.total());
        assertEquals(InvoiceStatus.PENDING, result.status());
        assertEquals(2, result.items().size());
        assertEquals(new BigDecimal("300.00"), result.items().get(0).lineTotal());
    }

    @Test
    void testSaveWithoutCustomerIdThrowsIllegalArgumentException() {
        InvoiceDto request = new InvoiceDto(
                null, null, null, "INV-2026-9002", "Sin cliente", null, InvoiceStatus.PENDING, null,
                List.of(new InvoiceItemDto("Ítem 1", 1, new BigDecimal("10.00")))
        );

        assertThrows(IllegalArgumentException.class, () -> invoiceService.save(request));
        verify(invoiceRepository, never()).saveAndFlush(any());
    }

    @Test
    void testSaveDuplicateInvoiceNumberThrowsException() {
        Customer customer = new Customer(1L, "Andrés", "Guzmán", "andres@example.com", "555-0101");
        Invoice existing = new Invoice();
        existing.setId(5L);
        existing.setInvoiceNumber("INV-DUP-001");

        InvoiceDto request = new InvoiceDto(
                null, 1L, null, "INV-DUP-001", "Duplicada", null, InvoiceStatus.PENDING, null,
                List.of(new InvoiceItemDto("Ítem", 1, new BigDecimal("50.00")))
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(invoiceRepository.findByInvoiceNumber("INV-DUP-001")).thenReturn(Optional.of(existing));

        assertThrows(InvoiceNumberAlreadyExistsException.class, () -> invoiceService.save(request));
        verify(invoiceRepository, never()).saveAndFlush(any());
    }

    @Test
    void testFindByCustomerIdNotFoundThrowsCustomerNotFoundException() {
        when(customerRepository.existsById(999L)).thenReturn(false);

        assertThrows(CustomerNotFoundException.class, () -> invoiceService.findByCustomerId(999L));
    }

    @Test
    void testUpdateReplacesItemsAndRecalculatesTotal() {
        Customer customer = new Customer(1L, "Andrés", "Guzmán", "andres@example.com", "555-0101");
        Invoice existing = new Invoice();
        existing.setId(1L);
        existing.setCustomer(customer);
        existing.setInvoiceNumber("INV-2026-0001");
        existing.setStatus(InvoiceStatus.PENDING);
        existing.setIssuedAt(OffsetDateTime.now());
        existing.addItem(new InvoiceItem("Viejo ítem", 1, new BigDecimal("100.00")));

        InvoiceDto updateDto = new InvoiceDto(
                1L, 1L, null, "INV-2026-0001", "Actualizada", null, InvoiceStatus.PAID, null,
                List.of(new InvoiceItemDto("Nuevo ítem", 3, new BigDecimal("80.00")))
        );

        when(invoiceRepository.findWithDetailsById(1L)).thenReturn(Optional.of(existing));
        when(invoiceRepository.findByInvoiceNumber("INV-2026-0001")).thenReturn(Optional.of(existing));
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<InvoiceDto> result = invoiceService.update(1L, updateDto);

        assertTrue(result.isPresent());
        assertEquals(InvoiceStatus.PAID, result.get().status());
        assertEquals(new BigDecimal("240.00"), result.get().total());
        assertEquals(1, result.get().items().size());
        assertEquals("Nuevo ítem", result.get().items().get(0).description());
    }
}
