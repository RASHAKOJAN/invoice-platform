package com.invoiceplatform.invoice.service;

import com.invoiceplatform.invoice.domain.Invoice;
import com.invoiceplatform.invoice.domain.InvoiceLineItem;
import com.invoiceplatform.invoice.events.InvoiceEventPublisher;
import com.invoiceplatform.invoice.repository.InvoiceRepository;
import com.invoiceplatform.invoice.web.dto.CreateInvoiceRequest;
import com.invoiceplatform.invoice.web.exception.InvoiceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceEventPublisher eventPublisher;
    private static final AtomicLong SEQUENCE = new AtomicLong(1000);

    @Transactional
    public Invoice createInvoice(CreateInvoiceRequest request) {
        String invoiceNumber = "INV-" + Instant.now().truncatedTo(ChronoUnit.DAYS).toEpochMilli() / 1000
                + "-" + SEQUENCE.incrementAndGet();

        Invoice invoice = Invoice.createDraft(invoiceNumber, request.customerName(), request.customerEmail(),
                request.currency().toUpperCase(), request.dueDate());

        request.lineItems().forEach(li ->
                invoice.addLineItem(InvoiceLineItem.create(li.description(), li.quantity(), li.unitPrice())));

        invoice.markSent();

        Invoice saved = invoiceRepository.save(invoice);
        eventPublisher.publishInvoiceCreated(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public Invoice getInvoice(UUID id) {
        return invoiceRepository.findById(id).orElseThrow(() -> new InvoiceNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Invoice> listInvoices() {
        return invoiceRepository.findAll();
    }

    @Transactional
    public Invoice cancelInvoice(UUID id) {
        Invoice invoice = getInvoice(id);
        String previousStatus = invoice.getStatus().name();
        invoice.setStatus(com.invoiceplatform.invoice.domain.InvoiceStatus.CANCELLED);
        Invoice saved = invoiceRepository.save(invoice);
        eventPublisher.publishStatusChanged(saved, previousStatus);
        return saved;
    }
}
