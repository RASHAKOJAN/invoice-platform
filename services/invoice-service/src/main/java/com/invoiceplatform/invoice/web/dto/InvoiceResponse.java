package com.invoiceplatform.invoice.web.dto;

import com.invoiceplatform.invoice.domain.Invoice;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record InvoiceResponse(
        UUID id,
        String invoiceNumber,
        String customerName,
        String customerEmail,
        String status,
        String currency,
        BigDecimal totalAmount,
        LocalDate dueDate,
        Instant createdAt,
        Instant updatedAt,
        List<LineItem> lineItems
) {
    public record LineItem(String description, BigDecimal quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
    }

    public static InvoiceResponse from(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getCustomerName(),
                invoice.getCustomerEmail(),
                invoice.getStatus().name(),
                invoice.getCurrency(),
                invoice.getTotalAmount(),
                invoice.getDueDate(),
                invoice.getCreatedAt(),
                invoice.getUpdatedAt(),
                invoice.getLineItems().stream()
                        .map(li -> new LineItem(li.getDescription(), li.getQuantity(), li.getUnitPrice(), li.getLineTotal()))
                        .toList()
        );
    }
}
