CREATE TABLE IF NOT EXISTS tickets (
    id BIGSERIAL PRIMARY KEY,
    purchase_id BIGINT NOT NULL,
    ticket_number VARCHAR(100) NOT NULL UNIQUE,
    seat_number VARCHAR(10),
    status VARCHAR(20) NOT NULL DEFAULT 'VALID',
    qr_code TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tickets_purchase_id ON tickets(purchase_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_tickets_number ON tickets(ticket_number);
CREATE INDEX IF NOT EXISTS idx_tickets_status ON tickets(status);