CREATE TABLE IF NOT EXISTS payments (
    id BIGSERIAL PRIMARY KEY,
    purchase_id BIGINT NOT NULL UNIQUE,
    payment_method VARCHAR(20) NOT NULL,
    card_holder_name VARCHAR(255),
    card_last_four_digits VARCHAR(4),
    card_type VARCHAR(50),
    payment_date TIMESTAMP NOT NULL DEFAULT NOW(),
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    transaction_id VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_payments_purchase_id ON payments(purchase_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_payments_transaction_id ON payments(transaction_id);
CREATE INDEX IF NOT EXISTS idx_payments_status ON payments(status);