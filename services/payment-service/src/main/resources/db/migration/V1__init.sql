-- Local read-model of invoices, built from InvoiceCreatedEvent (invoice.created.v1).
-- payment-service never queries invoice-service's database directly.
CREATE TABLE invoice_refs (
    invoice_id      UUID PRIMARY KEY,
    invoice_number  VARCHAR(32) NOT NULL,
    customer_email  VARCHAR(255) NOT NULL,
    total_amount    NUMERIC(14, 2) NOT NULL,
    currency        VARCHAR(3) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE payments (
    id              UUID PRIMARY KEY,
    invoice_id      UUID NOT NULL REFERENCES invoice_refs(invoice_id),
    invoice_number  VARCHAR(32) NOT NULL,
    amount          NUMERIC(14, 2) NOT NULL,
    method          VARCHAR(32) NOT NULL,
    paid_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_payments_invoice_id ON payments(invoice_id);
