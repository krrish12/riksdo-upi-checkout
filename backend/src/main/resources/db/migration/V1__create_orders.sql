CREATE TABLE orders (
  id BIGSERIAL PRIMARY KEY,
  order_code VARCHAR(40) NOT NULL UNIQUE,
  customer_name VARCHAR(100) NOT NULL,
  email VARCHAR(180) NOT NULL,
  whatsapp VARCHAR(30) NOT NULL,
  amount_paise INTEGER NOT NULL,
  currency VARCHAR(3) NOT NULL DEFAULT 'INR',
  upi_id VARCHAR(120) NOT NULL,
  utr VARCHAR(80),
  payment_date DATE,
  status VARCHAR(24) NOT NULL,
  download_token_hash VARCHAR(128),
  download_token_expires_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  verified_at TIMESTAMPTZ,
  delivered_at TIMESTAMPTZ
);
CREATE UNIQUE INDEX uq_orders_utr ON orders(utr) WHERE utr IS NOT NULL;
CREATE INDEX ix_orders_status_created ON orders(status, created_at DESC);
