SET NAMES utf8mb4;
USE payment_db;

INSERT IGNORE INTO payments (id, order_id, amount, method, status, created_at) VALUES
(1, 5, 31980000.00, 'BANK_TRANSFER', 'PAID', NOW()),
(2, 6, 7990000.00, 'QR', 'PAID', NOW()),
(3, 7, 7990000.00, 'COD', 'PENDING', NOW());
