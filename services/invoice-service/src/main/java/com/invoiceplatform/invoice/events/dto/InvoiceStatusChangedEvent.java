package com.invoiceplatform.invoice.events.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Published by invoice-service on topic "invoice.status-changed.v1" whenever
 * an invoice transitions state (SENT, PAID, OVERDUE, CANCELLED).
 */
public record InvoiceStatusChangedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID invoiceId,
        String invoiceNumber,
        String previousStatus,
        String newStatus
) {
    public static InvoiceStatusChangedEvent of(UUID invoiceId, String invoiceNumber,
                                                String previousStatus, String newStatus) {
        return new InvoiceStatusChangedEvent(UUID.randomUUID(), Instant.now(), invoiceId, invoiceNumber,
                previousStatus, newStatus);
    }
}
