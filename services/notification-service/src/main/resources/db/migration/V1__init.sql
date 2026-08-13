CREATE TABLE notifications (
    id              UUID PRIMARY KEY,
    recipient       VARCHAR(255) NOT NULL,
    channel         VARCHAR(32) NOT NULL,
    event_type      VARCHAR(64) NOT NULL,
    subject         VARCHAR(255) NOT NULL,
    body            TEXT NOT NULL,
    related_invoice VARCHAR(32),
    sent_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_notifications_recipient ON notifications(recipient);
CREATE INDEX idx_notifications_sent_at ON notifications(sent_at);
