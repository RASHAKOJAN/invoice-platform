CREATE TABLE invoices (
    id              UUID PRIMARY KEY,
    invoice_number  VARCHAR(32) NOT NULL UNIQUE,
    customer_name   VARCHAR(255) NOT NULL,
    customer_email  VARCHAR(255) NOT NULL,
    status          VARCHAR(32) NOT NULL,
    currency        VARCHAR(3) NOT NULL DEFAULT 'USD',
    total_amount    NUMERIC(14, 2) NOT NULL,
    due_date        DATE NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE invoice_line_items (
    id              UUID PRIMARY KEY,
    invoice_id      UUID NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
    description     VARCHAR(500) NOT NULL,
    quantity        NUMERIC(10, 2) NOT NULL,
    unit_price      NUMERIC(14, 2) NOT NULL,
    line_total      NUMERIC(14, 2) NOT NULL
);

CREATE INDEX idx_invoice_line_items_invoice_id ON invoice_line_items(invoice_id);
CREATE INDEX idx_invoices_status ON invoices(status);
CREATE INDEX idx_invoices_customer_email ON invoices(customer_email);
