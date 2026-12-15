package com.andres.course.agy.springboot.springapi.app.services;

import com.andres.course.agy.springboot.springapi.app.dto.InvoiceDto;
import com.andres.course.agy.springboot.springapi.app.exceptions.CustomerNotFoundException;
import com.andres.course.agy.springboot.springapi.app.exceptions.InvoiceNumberAlreadyExistsException;
import com.andres.course.agy.springboot.springapi.app.mappers.InvoiceMapper;
import com.andres.course.agy.springboot.springapi.app.models.Customer;
import com.andres.course.agy.springboot.springapi.app.models.Invoice;
import com.andres.course.agy.springboot.springapi.app.models.InvoiceItem;
import com.andres.course.agy.springboot.springapi.app.models.InvoiceStatus;
import com.andres.course.agy.springboot.springapi.app.repositories.CustomerRepository;
import com.andres.course.agy.springboot.springapi.app.repositories.InvoiceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceMapper invoiceMapper;

    public InvoiceServiceImpl(InvoiceRepository invoiceRepository,
                              CustomerRepository customerRepository,
                              InvoiceMapper invoiceMapper) {
        this.invoiceRepository = invoiceRepository;
        this.customerRepository = customerRepository;
        this.invoiceMapper = invoiceMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceDto> findAll() {
        return invoiceRepository.findAllByOrderByIssuedAtDescIdDesc()
                .stream()
                .map(invoiceMapper::entityToDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InvoiceDto> findAll(Pageable pageable) {
        return invoiceRepository.findAll(pageable)
                .map(invoiceMapper::entityToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InvoiceDto> findAll(String search, Long customerId, Pageable pageable) {
        if (customerId != null && !customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException("Cliente no encontrado con id: " + customerId);
        }
        if (search != null && !search.isBlank()) {
            return invoiceRepository.search(search.trim(), customerId, pageable)
                    .map(invoiceMapper::entityToDto);
        }
        if (customerId != null) {
            return invoiceRepository.findByCustomerId(customerId, pageable)
                    .map(invoiceMapper::entityToDto);
        }
        return findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceDto> findByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException("Cliente no encontrado con id: " + customerId);
        }
        return invoiceRepository.findByCustomerIdOrderByIssuedAtDescIdDesc(customerId)
                .stream()
                .map(invoiceMapper::entityToDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InvoiceDto> findById(Long id) {
        return invoiceRepository.findWithDetailsById(id)
                .map(invoiceMapper::entityToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InvoiceDto> findByInvoiceNumber(String invoiceNumber) {
        return invoiceRepository.findWithDetailsByInvoiceNumber(invoiceNumber)
                .map(invoiceMapper::entityToDto);
    }

    @Override
    @Transactional
    public InvoiceDto save(InvoiceDto invoiceDto) {
        if (invoiceDto.customerId() == null) {
            throw new IllegalArgumentException("El id del cliente (customerId) es obligatorio");
        }
        return saveForCustomer(invoiceDto.customerId(), invoiceDto);
    }

    @Override
    @Transactional
    public InvoiceDto saveForCustomer(Long customerId, InvoiceDto invoiceDto) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Cliente no encontrado con id: " + customerId));

        if (invoiceRepository.findByInvoiceNumber(invoiceDto.invoiceNumber()).isPresent()) {
            throw new InvoiceNumberAlreadyExistsException(
                    "El número de factura '" + invoiceDto.invoiceNumber() + "' ya está en uso");
        }

        Invoice invoice = invoiceMapper.dtoToEntity(invoiceDto);
        invoice.setId(null);
        invoice.setCustomer(customer);
        if (invoice.getStatus() == null) {
            invoice.setStatus(InvoiceStatus.PENDING);
        }
        if (invoice.getIssuedAt() == null) {
            invoice.setIssuedAt(OffsetDateTime.now());
        }
        invoice.recalculateTotal();

        Invoice savedInvoice = invoiceRepository.saveAndFlush(invoice);
        return invoiceMapper.entityToDto(savedInvoice);
    }

    @Override
    @Transactional
    public Optional<InvoiceDto> update(Long id, InvoiceDto invoiceDto) {
        return invoiceRepository.findWithDetailsById(id).map(invoiceDb -> {
            invoiceRepository.findByInvoiceNumber(invoiceDto.invoiceNumber())
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new InvoiceNumberAlreadyExistsException(
                                "El número de factura '" + invoiceDto.invoiceNumber() + "' ya está en uso");
                    });

            if (invoiceDto.customerId() != null
                    && !invoiceDto.customerId().equals(invoiceDb.getCustomer().getId())) {
                Customer customer = customerRepository.findById(invoiceDto.customerId())
                        .orElseThrow(() -> new CustomerNotFoundException(
                                "Cliente no encontrado con id: " + invoiceDto.customerId()));
                invoiceDb.setCustomer(customer);
            }

            invoiceDb.setInvoiceNumber(invoiceDto.invoiceNumber());
            invoiceDb.setDescription(invoiceDto.description());
            if (invoiceDto.status() != null) {
                invoiceDb.setStatus(invoiceDto.status());
            }
            if (invoiceDto.issuedAt() != null) {
                invoiceDb.setIssuedAt(invoiceDto.issuedAt());
            }

            List<InvoiceItem> updatedItems = invoiceDto.items().stream()
                    .map(invoiceMapper::itemDtoToEntity)
                    .toList();
            invoiceDb.replaceItems(updatedItems);

            Invoice updatedInvoice = invoiceRepository.saveAndFlush(invoiceDb);
            return invoiceMapper.entityToDto(updatedInvoice);
        });
    }

    @Override
    @Transactional
    public Optional<InvoiceDto> delete(Long id) {
        return invoiceRepository.findWithDetailsById(id).map(invoiceDb -> {
            InvoiceDto deletedDto = invoiceMapper.entityToDto(invoiceDb);
            invoiceRepository.delete(invoiceDb);
            return deletedDto;
        });
    }
}
