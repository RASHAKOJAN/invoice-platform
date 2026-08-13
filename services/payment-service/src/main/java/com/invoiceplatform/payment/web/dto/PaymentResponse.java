package com.invoiceplatform.payment.web.dto;

import com.invoiceplatform.payment.domain.Payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID invoiceId,
        String invoiceNumber,
        BigDecimal amount,
        String method,
        Instant paidAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(payment.getId(), payment.getInvoiceId(), payment.getInvoiceNumber(),
                payment.getAmount(), payment.getMethod(), payment.getPaidAt());
    }
}
