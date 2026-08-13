package com.invoiceplatform.invoice.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "invoice_line_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceLineItem {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false)
    private BigDecimal quantity;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "line_total", nullable = false)
    private BigDecimal lineTotal;

    public static InvoiceLineItem create(String description, BigDecimal quantity, BigDecimal unitPrice) {
        InvoiceLineItem item = new InvoiceLineItem();
        item.id = UUID.randomUUID();
        item.description = description;
        item.quantity = quantity;
        item.unitPrice = unitPrice;
        item.lineTotal = quantity.multiply(unitPrice);
        return item;
    }
}
