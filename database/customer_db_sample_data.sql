SET NAMES utf8mb4;
USE customer_db;

INSERT IGNORE INTO customers (id, full_name, email, phone, address, points) VALUES
(1, 'Nguyễn Văn An', 'nguyenvanan@example.com', '0901234567', '123 Lê Lợi, Quận 1, TP.HCM', 120),
(2, 'Trần Thị Bình', 'tranthibinh@example.com', '0912345678', '45 Nguyễn Huệ, Quận 1, TP.HCM', 85),
(3, 'Lê Hoàng Cường', 'lehoangcuong@example.com', '0923456789', '78 Võ Văn Tần, Quận 3, TP.HCM', 200),
(4, 'Phạm Minh Dung', 'phamminhdung@example.com', '0934567890', '12 Điện Biên Phủ, Bình Thạnh, TP.HCM', 40),
(5, 'Hoàng Gia Huy', 'hoanggiahuy@example.com', '0945678901', '90 Cách Mạng Tháng 8, Quận 10, TP.HCM', 310);
