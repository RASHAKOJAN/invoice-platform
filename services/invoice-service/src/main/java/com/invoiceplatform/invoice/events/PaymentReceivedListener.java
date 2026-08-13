package com.invoiceplatform.invoice.events;

import com.invoiceplatform.invoice.domain.Invoice;
import com.invoiceplatform.invoice.domain.InvoiceStatus;
import com.invoiceplatform.invoice.events.dto.PaymentReceivedEvent;
import com.invoiceplatform.invoice.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reacts to payments recorded by payment-service. This is what keeps
 * invoice-service and payment-service decoupled: invoice-service never calls
 * payment-service synchronously, it just reacts to facts that already happened.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentReceivedListener {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceEventPublisher eventPublisher;

    @KafkaListener(topics = "${app.kafka.topics.payment-received}", groupId = "invoice-service")
    @Transactional
    public void onPaymentReceived(PaymentReceivedEvent event) {
        log.info("Received PaymentReceivedEvent for invoice {}", event.invoiceId());

        invoiceRepository.findById(event.invoiceId()).ifPresentOrElse(invoice -> {
            if (invoice.getStatus() == InvoiceStatus.PAID) {
                log.info("Invoice {} already marked PAID, ignoring duplicate payment event", invoice.getInvoiceNumber());
                return;
            }
            String previousStatus = invoice.getStatus().name();
            invoice.markPaid();
            invoiceRepository.save(invoice);
            eventPublisher.publishStatusChanged(invoice, previousStatus);
        }, () -> log.warn("Received payment for unknown invoice {}", event.invoiceId()));
    }
}
