ALTER TABLE fines
    ADD COLUMN paid_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 AFTER amount,
    MODIFY COLUMN status
        ENUM('UNPAID', 'PARTIALLY_PAID', 'PAID', 'WAIVED')
        NOT NULL DEFAULT 'UNPAID';

UPDATE fines
SET paid_amount = amount
WHERE status = 'PAID';
