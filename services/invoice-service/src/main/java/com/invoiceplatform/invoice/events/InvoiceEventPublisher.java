package com.invoiceplatform.invoice.events;

import com.invoiceplatform.invoice.domain.Invoice;
import com.invoiceplatform.invoice.events.dto.InvoiceCreatedEvent;
import com.invoiceplatform.invoice.events.dto.InvoiceStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InvoiceEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.invoice-created}")
    private String invoiceCreatedTopic;

    @Value("${app.kafka.topics.invoice-status-changed}")
    private String invoiceStatusChangedTopic;

    public void publishInvoiceCreated(Invoice invoice) {
        InvoiceCreatedEvent event = InvoiceCreatedEvent.of(
                invoice.getId(), invoice.getInvoiceNumber(), invoice.getCustomerName(),
                invoice.getCustomerEmail(), invoice.getTotalAmount(), invoice.getCurrency());
        log.info("Publishing InvoiceCreatedEvent for invoice {}", invoice.getInvoiceNumber());
        kafkaTemplate.send(invoiceCreatedTopic, invoice.getId().toString(), event);
    }

    public void publishStatusChanged(Invoice invoice, String previousStatus) {
        InvoiceStatusChangedEvent event = InvoiceStatusChangedEvent.of(
                invoice.getId(), invoice.getInvoiceNumber(), previousStatus, invoice.getStatus().name());
        log.info("Publishing InvoiceStatusChangedEvent {} -> {} for invoice {}",
                previousStatus, invoice.getStatus(), invoice.getInvoiceNumber());
        kafkaTemplate.send(invoiceStatusChangedTopic, invoice.getId().toString(), event);
    }
}
