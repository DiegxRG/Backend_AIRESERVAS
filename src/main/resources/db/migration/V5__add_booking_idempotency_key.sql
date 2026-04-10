ALTER TABLE bookings
ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(80);

CREATE UNIQUE INDEX IF NOT EXISTS uq_bookings_idempotency_key
ON bookings(idempotency_key)
WHERE idempotency_key IS NOT NULL;
