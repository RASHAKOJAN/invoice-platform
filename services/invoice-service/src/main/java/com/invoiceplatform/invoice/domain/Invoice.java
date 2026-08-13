package com.invoiceplatform.invoice.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "invoices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "invoice_number", nullable = false, unique = true, length = 32)
    private String invoiceNumber;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private InvoiceStatus status;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<InvoiceLineItem> lineItems = new ArrayList<>();

    public static Invoice createDraft(String invoiceNumber, String customerName, String customerEmail,
                                       String currency, LocalDate dueDate) {
        Invoice invoice = new Invoice();
        invoice.id = UUID.randomUUID();
        invoice.invoiceNumber = invoiceNumber;
        invoice.customerName = customerName;
        invoice.customerEmail = customerEmail;
        invoice.status = InvoiceStatus.DRAFT;
        invoice.currency = currency;
        invoice.totalAmount = BigDecimal.ZERO;
        invoice.dueDate = dueDate;
        Instant now = Instant.now();
        invoice.createdAt = now;
        invoice.updatedAt = now;
        return invoice;
    }

    public void addLineItem(InvoiceLineItem item) {
        item.setInvoice(this);
        this.lineItems.add(item);
        this.totalAmount = this.totalAmount.add(item.getLineTotal());
        this.updatedAt = Instant.now();
    }

    public void markSent() {
        this.status = InvoiceStatus.SENT;
        this.updatedAt = Instant.now();
    }

    public void markPaid() {
        this.status = InvoiceStatus.PAID;
        this.updatedAt = Instant.now();
    }

    public void markOverdue() {
        this.status = InvoiceStatus.OVERDUE;
        this.updatedAt = Instant.now();
    }
}
