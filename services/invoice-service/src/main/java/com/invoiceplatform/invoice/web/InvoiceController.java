package com.invoiceplatform.invoice.web;

import com.invoiceplatform.invoice.domain.Invoice;
import com.invoiceplatform.invoice.service.InvoiceService;
import com.invoiceplatform.invoice.web.dto.CreateInvoiceRequest;
import com.invoiceplatform.invoice.web.dto.InvoiceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoices", description = "Create and track invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    @PostMapping
    @Operation(summary = "Create a new invoice; publishes InvoiceCreatedEvent to Kafka")
    public ResponseEntity<InvoiceResponse> createInvoice(@Valid @RequestBody CreateInvoiceRequest request) {
        Invoice invoice = invoiceService.createInvoice(request);
        InvoiceResponse response = InvoiceResponse.from(invoice);
        return ResponseEntity.created(URI.create("/api/v1/invoices/" + invoice.getId())).body(response);
    }

    @GetMapping("/{id}")
    public InvoiceResponse getInvoice(@PathVariable UUID id) {
        return InvoiceResponse.from(invoiceService.getInvoice(id));
    }

    @GetMapping
    public List<InvoiceResponse> listInvoices() {
        return invoiceService.listInvoices().stream().map(InvoiceResponse::from).toList();
    }

    @PostMapping("/{id}/cancel")
    public InvoiceResponse cancelInvoice(@PathVariable UUID id) {
        return InvoiceResponse.from(invoiceService.cancelInvoice(id));
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.status(HttpStatus.OK).body("invoice-service is up");
    }
}
