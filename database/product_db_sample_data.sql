SET NAMES utf8mb4;
USE product_db;

-- 1. Dữ liệu mẫu bảng categories (6 bản ghi)
INSERT IGNORE INTO categories (id, name, description) VALUES
(1, 'Laptop', 'Các dòng máy tính xách tay phục vụ học tập, văn phòng và đồ họa'),
(2, 'Tai nghe', 'Tai nghe chụp tai, nhét tai không dây và có dây chất lượng cao'),
(4, 'Chuột máy tính', 'Chuột văn phòng và chuột gaming có dây, không dây'),
(5, 'Bàn phím', 'Bàn phím cơ và bàn phím văn phòng'),
(6, 'Điện thoại', 'Điện thoại thông minh chính hãng nhiều phân khúc'),
(7, 'Màn hình', 'Màn hình máy tính độ phân giải cao cho làm việc và giải trí');

-- 2. Dữ liệu mẫu bảng brands (6 bản ghi)
INSERT IGNORE INTO brands (id, name, description) VALUES
(1, 'Dell', 'Thương hiệu máy tính và thiết bị công nghệ đến từ Mỹ'),
(2, 'Sony', 'Thương hiệu điện tử và âm thanh nổi tiếng đến từ Nhật Bản'),
(4, 'Logitech', 'Thương hiệu phụ kiện máy tính hàng đầu đến từ Thụy Sĩ'),
(5, 'Apple', 'Thương hiệu công nghệ cao cấp đến từ Mỹ'),
(6, 'Asus', 'Thương hiệu máy tính và linh kiện đến từ Đài Loan'),
(7, 'Samsung', 'Tập đoàn công nghệ đa quốc gia đến từ Hàn Quốc');

-- 3. Dữ liệu mẫu bảng products (10 bản ghi)
INSERT IGNORE INTO products (id, name, price, quantity, category_id, brand_id) VALUES
(1, 'Laptop Dell Inspiron 15', 15990000.00, 20, 1, 1),
(2, 'Tai nghe Sony WH-1000XM5', 7990000.00, 35, 2, 2),
(4, 'Chuột Logitech G102', 590000.00, 50, 4, 4),
(5, 'Laptop MacBook Air M2', 24990000.00, 15, 1, 5),
(6, 'Laptop Asus Vivobook 15', 13490000.00, 25, 1, 6),
(7, 'Bàn phím cơ Logitech G Pro X', 2890000.00, 30, 5, 4),
(8, 'Điện thoại iPhone 15 128GB', 19990000.00, 18, 6, 5),
(9, 'Điện thoại Samsung Galaxy S24', 17990000.00, 22, 6, 7),
(10, 'Màn hình Dell UltraSharp 24 inch', 6490000.00, 14, 7, 1),
(11, 'Màn hình Samsung Odyssey G4 25 inch', 5290000.00, 16, 7, 7);

-- 4. Dữ liệu mẫu bảng product_images (10 bản ghi)
INSERT IGNORE INTO product_images (id, product_id, image_url) VALUES
(1, 1, 'https://placehold.co/400x300?text=Dell+Inspiron+15'),
(2, 2, 'https://placehold.co/400x300?text=Sony+WH-1000XM5'),
(4, 4, 'https://placehold.co/400x300?text=Logitech+G102'),
(5, 5, 'https://placehold.co/400x300?text=MacBook+Air+M2'),
(6, 6, 'https://placehold.co/400x300?text=Asus+Vivobook+15'),
(7, 7, 'https://placehold.co/400x300?text=Logitech+G+Pro+X'),
(8, 8, 'https://placehold.co/400x300?text=iPhone+15'),
(9, 9, 'https://placehold.co/400x300?text=Galaxy+S24'),
(10, 10, 'https://placehold.co/400x300?text=Dell+UltraSharp+24'),
(11, 11, 'https://placehold.co/400x300?text=Samsung+Odyssey+G4');
