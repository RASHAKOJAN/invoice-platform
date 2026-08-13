package com.invoiceplatform.payment.web.exception;

import java.util.UUID;

/**
 * Thrown when a payment references an invoice payment-service hasn't seen
 * an InvoiceCreatedEvent for yet. Under normal operation this is transient
 * (Kafka consumer lag) and the client should retry.
 */
public class InvoiceUnknownException extends RuntimeException {
    public InvoiceUnknownException(UUID invoiceId) {
        super("Unknown invoice (no InvoiceCreatedEvent seen yet): " + invoiceId);
    }
}
