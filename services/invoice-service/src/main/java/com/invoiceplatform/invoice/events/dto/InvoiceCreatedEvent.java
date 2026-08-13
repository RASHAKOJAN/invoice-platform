package com.invoiceplatform.invoice.events.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Published by invoice-service on topic "invoice.created.v1" whenever a new
 * invoice is created. Consumed by payment-service (to know which invoices
 * exist) and notification-service (to notify the customer).
 */
public record InvoiceCreatedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID invoiceId,
        String invoiceNumber,
        String customerName,
        String customerEmail,
        BigDecimal totalAmount,
        String currency
) {
    public static InvoiceCreatedEvent of(UUID invoiceId, String invoiceNumber, String customerName,
                                          String customerEmail, BigDecimal totalAmount, String currency) {
        return new InvoiceCreatedEvent(UUID.randomUUID(), Instant.now(), invoiceId, invoiceNumber,
                customerName, customerEmail, totalAmount, currency);
    }
}
