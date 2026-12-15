package com.andres.course.agy.springboot.springapi.app.controllers;

import com.andres.course.agy.springboot.springapi.app.dto.InvoiceDto;
import com.andres.course.agy.springboot.springapi.app.exceptions.InvoiceNotFoundException;
import com.andres.course.agy.springboot.springapi.app.services.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/invoices")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<InvoiceDto>> findAll() {
        return ResponseEntity.ok(invoiceService.findAll());
    }

    @GetMapping("/invoices/page")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Page<InvoiceDto>> findAllPaged(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long customerId,
            @PageableDefault(page = 0, size = 10, sort = "issuedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(invoiceService.findAll(search, customerId, pageable));
    }

    @GetMapping("/invoices/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<InvoiceDto> findById(@PathVariable Long id) {
        return invoiceService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new InvoiceNotFoundException("Factura no encontrada con id: " + id));
    }

    @GetMapping("/invoices/number/{invoiceNumber}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<InvoiceDto> findByInvoiceNumber(@PathVariable String invoiceNumber) {
        return invoiceService.findByInvoiceNumber(invoiceNumber)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new InvoiceNotFoundException(
                        "Factura no encontrada con número: " + invoiceNumber));
    }

    @GetMapping("/customers/{customerId}/invoices")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<InvoiceDto>> findByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(invoiceService.findByCustomerId(customerId));
    }

    @PostMapping("/invoices")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InvoiceDto> create(@Valid @RequestBody InvoiceDto invoiceDto) {
        InvoiceDto savedInvoice = invoiceService.save(invoiceDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedInvoice);
    }

    @PostMapping("/customers/{customerId}/invoices")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InvoiceDto> createForCustomer(
            @PathVariable Long customerId,
            @Valid @RequestBody InvoiceDto invoiceDto) {
        InvoiceDto savedInvoice = invoiceService.saveForCustomer(customerId, invoiceDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedInvoice);
    }

    @PutMapping("/invoices/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InvoiceDto> update(
            @PathVariable Long id,
            @Valid @RequestBody InvoiceDto invoiceDto) {
        return invoiceService.update(id, invoiceDto)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new InvoiceNotFoundException("Factura no encontrada con id: " + id));
    }

    @DeleteMapping("/invoices/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InvoiceDto> delete(@PathVariable Long id) {
        return invoiceService.delete(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new InvoiceNotFoundException("Factura no encontrada con id: " + id));
    }
}
