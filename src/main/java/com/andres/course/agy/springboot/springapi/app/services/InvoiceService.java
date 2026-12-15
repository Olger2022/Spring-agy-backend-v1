package com.andres.course.agy.springboot.springapi.app.services;

import com.andres.course.agy.springboot.springapi.app.dto.InvoiceDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface InvoiceService {

    List<InvoiceDto> findAll();

    Page<InvoiceDto> findAll(Pageable pageable);

    Page<InvoiceDto> findAll(String search, Long customerId, Pageable pageable);

    List<InvoiceDto> findByCustomerId(Long customerId);

    Optional<InvoiceDto> findById(Long id);

    Optional<InvoiceDto> findByInvoiceNumber(String invoiceNumber);

    InvoiceDto save(InvoiceDto invoiceDto);

    InvoiceDto saveForCustomer(Long customerId, InvoiceDto invoiceDto);

    Optional<InvoiceDto> update(Long id, InvoiceDto invoiceDto);

    Optional<InvoiceDto> delete(Long id);
}
