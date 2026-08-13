package com.invoiceplatform.payment.events;

import com.invoiceplatform.payment.domain.InvoiceRef;
import com.invoiceplatform.payment.events.dto.InvoiceCreatedEvent;
import com.invoiceplatform.payment.repository.InvoiceRefRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class InvoiceCreatedListener {

    private final InvoiceRefRepository invoiceRefRepository;

    @KafkaListener(topics = "${app.kafka.topics.invoice-created}", groupId = "payment-service")
    @Transactional
    public void onInvoiceCreated(InvoiceCreatedEvent event) {
        log.info("Materializing invoice ref for {}", event.invoiceNumber());

        if (invoiceRefRepository.existsById(event.invoiceId())) {
            log.debug("Invoice ref {} already exists, skipping", event.invoiceId());
            return;
        }

        InvoiceRef ref = new InvoiceRef(
                event.invoiceId(), event.invoiceNumber(), event.customerEmail(),
                event.totalAmount(), event.currency(), event.occurredAt());
        invoiceRefRepository.save(ref);
    }
}
