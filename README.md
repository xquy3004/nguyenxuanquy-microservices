# nguyenxuanquy-microservices

## Cấu trúc đồ án

```text
nguyenxuanquy-microservices/
├── backend/
│   ├── product-service/
│   └── order-service/
├── frontend/
│   ├── admin/
│   └── client/
├── .gitignore
└── README.md
```

## Hai service đầu tiên

| Service | Package | Database | Cổng |
| --- | --- | --- | --- |
| product-service | com.example.productservice | MariaDB/XAMPP: product_db (được giảng viên cho phép) | 8081 |
| order-service | com.example.orderservice | SQL Server: order_db | 8082 |

## Phần C - Thiết kế Database cho hai service đầu tiên

Thiết kế CRUD cơ bản dưới đây sử dụng 8 bảng tham khảo ở phần C của Lab 2, phù hợp với chức năng danh mục, thương hiệu, sản phẩm, ảnh, giỏ hàng và đơn hàng trong phần phân tích đề tài.

### Product Service - product_db

| Bảng | Các trường dự kiến |
| --- | --- |
| categories | id, name, description |
| brands | id, name, description |
| products | id, name, price, quantity, category_id, brand_id |
| product_images | id, product_id, image_url |

Quan hệ trong service: `products.category_id` tham chiếu `categories.id`; `products.brand_id` tham chiếu `brands.id`; `product_images.product_id` tham chiếu `products.id`.

### Order Service - order_db

| Bảng | Các trường dự kiến |
| --- | --- |
| orders | id, customer_id, status, total_amount |
| order_items | id, order_id, product_id, quantity, unit_price |
| carts | id, customer_id |
| cart_items | id, cart_id, product_id, quantity |

Quan hệ trong service: `order_items.order_id` tham chiếu `orders.id`; `cart_items.cart_id` tham chiếu `carts.id`. Các trường `product_id` và `customer_id` chỉ lưu ID của service khác, không tạo khóa ngoại hoặc truy cập Database của service đó.

Khóa chính dùng `Long` tự tăng; số lượng dùng `Integer`; các trường tiền tệ dùng `BigDecimal`. Entity và quan hệ JPA sẽ được xây dựng ở phần D và E. Theo cách 2 của Lab 2, Database được tạo rỗng trước; Hibernate tạo/cập nhật bảng bằng `spring.jpa.hibernate.ddl-auto=update` khi chạy service có Entity.

### Trạng thái kiểm tra phần C

- `product_db` sử dụng MariaDB 10.4.32 của XAMPP. Sinh viên xác nhận giảng viên cho phép dùng XAMPP cho Lab này.
- `order_db` đã tồn tại trên SQL Server, chưa có bảng.
- Hai service đã khởi động và kết nối thành công với Database đang cấu hình; thư viện đọc `.env` là `spring-dotenv:4.0.0`.

## Phần D - CRUD Product Service

Đã xây dựng Entity, Repository, Service và Controller cho `categories`, `brands`, `products`, `product_images`. Hibernate tạo bảng và khóa ngoại trong `product_db` khi khởi động service.

| Tài nguyên | Đường dẫn |
| --- | --- |
| Danh mục | `/api/categories` |
| Thương hiệu | `/api/brands` |
| Sản phẩm | `/api/products` |
| Hình ảnh sản phẩm | `/api/product-images` |

Mỗi đường dẫn hỗ trợ `GET` danh sách, `POST` thêm mới; đường dẫn có `/{id}` hỗ trợ `GET` chi tiết, `PUT` cập nhật và `DELETE` xóa. HTTP Status: đọc/sửa thành công `200`, tạo thành công `201`, xóa thành công `204`, dữ liệu không hợp lệ `400`, ID không tồn tại `404`, xóa dữ liệu đang được tham chiếu `409`.

Ví dụ body cho danh mục hoặc thương hiệu:

```json
{"name": "Tên", "description": "Mô tả"}
```

Ví dụ body cho sản phẩm, với ID danh mục và thương hiệu đã tạo trước:

```json
{"name": "Sản phẩm", "price": 125000.50, "quantity": 10, "category": {"id": 1}, "brand": {"id": 1}}
```

Ví dụ body cho hình ảnh, với ID sản phẩm đã tạo trước:

```json
{"product": {"id": 1}, "imageUrl": "https://example.com/product.png"}
```

### Kiểm thử Postman

Import `backend/product-service/postman/Lab02-Product-Service.postman_collection.json` vào Postman. Khi Product Service đang chạy trên cổng `8081`, chạy toàn bộ collection bằng Collection Runner theo thứ tự các thư mục. Collection tự lấy ID từ phản hồi tạo mới, kiểm tra CRUD và lỗi, rồi xóa các bản ghi thử do collection tạo.

Collection đã được thực thi bằng Newman: 60 requests, 77 assertions, không có lỗi. Đã đối chiếu dữ liệu tạo/sửa trực tiếp trong Database và xác nhận các bản ghi thử được xóa sau khi kiểm tra. Bước `clean compile` thành công.

MariaDB/XAMPP vẫn có cảnh báo nhận diện phiên bản từ Hibernate MySQLDialect; việc tạo bảng, khóa ngoại và các API CRUD nêu trên đã được kiểm thử thành công trên hệ Database này.
