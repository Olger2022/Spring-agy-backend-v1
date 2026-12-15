package com.andres.course.agy.springboot.springapi.app.mappers;

import com.andres.course.agy.springboot.springapi.app.dto.InvoiceDto;
import com.andres.course.agy.springboot.springapi.app.dto.InvoiceItemDto;
import com.andres.course.agy.springboot.springapi.app.models.Customer;
import com.andres.course.agy.springboot.springapi.app.models.Invoice;
import com.andres.course.agy.springboot.springapi.app.models.InvoiceItem;
import com.andres.course.agy.springboot.springapi.app.models.InvoiceStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InvoiceMapper {

    public InvoiceDto entityToDto(Invoice invoice) {
        if (invoice == null) {
            return null;
        }
        Customer customer = invoice.getCustomer();
        Long customerId = customer != null ? customer.getId() : null;
        String customerName = customer != null
                ? (customer.getName() + " " + customer.getLastname()).trim()
                : null;

        List<InvoiceItemDto> itemDtos = invoice.getItems() == null
                ? List.of()
                : invoice.getItems().stream()
                        .map(this::itemEntityToDto)
                        .toList();

        return new InvoiceDto(
                invoice.getId(),
                customerId,
                customerName,
                invoice.getInvoiceNumber(),
                invoice.getDescription(),
                invoice.getTotal(),
                invoice.getStatus(),
                invoice.getIssuedAt(),
                itemDtos
        );
    }

    public Invoice dtoToEntity(InvoiceDto dto) {
        if (dto == null) {
            return null;
        }
        Invoice invoice = new Invoice();
        invoice.setId(dto.id());
        invoice.setInvoiceNumber(dto.invoiceNumber());
        invoice.setDescription(dto.description());
        invoice.setStatus(dto.status() != null ? dto.status() : InvoiceStatus.PENDING);
        invoice.setIssuedAt(dto.issuedAt());

        if (dto.items() != null) {
            List<InvoiceItem> items = dto.items().stream()
                    .map(this::itemDtoToEntity)
                    .toList();
            invoice.replaceItems(items);
        }
        return invoice;
    }

    public InvoiceItemDto itemEntityToDto(InvoiceItem item) {
        if (item == null) {
            return null;
        }
        return new InvoiceItemDto(
                item.getId(),
                item.getDescription(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal()
        );
    }

    public InvoiceItem itemDtoToEntity(InvoiceItemDto dto) {
        if (dto == null) {
            return null;
        }
        InvoiceItem item = new InvoiceItem();
        item.setDescription(dto.description());
        item.setQuantity(dto.quantity());
        item.setUnitPrice(dto.unitPrice());
        return item;
    }
}
