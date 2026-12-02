INSERT INTO "timeDeposits" (id, "planType", days, balance) VALUES
    (1, 'basic', 45, 1234567.00),
    (2, 'student', 120, 5000.00),
    (3, 'premium', 60, 25000.00),
    (4, 'basic', 15, 1500.00);

INSERT INTO withdrawals (id, "timeDepositId", amount, date) VALUES
    (1, 1, 500.00, '2026-01-15'),
    (2, 1, 250.00, '2026-02-20'),
    (3, 3, 1000.00, '2026-03-10');

SELECT setval(pg_get_serial_sequence('"timeDeposits"', 'id'), (SELECT COALESCE(MAX(id), 1) FROM "timeDeposits"));
SELECT setval(pg_get_serial_sequence('withdrawals', 'id'), (SELECT COALESCE(MAX(id), 1) FROM withdrawals));
