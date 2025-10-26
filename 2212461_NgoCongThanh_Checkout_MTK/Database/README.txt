Database Pack for Checkout Demo
- sample-cart.json : dữ liệu giỏ hàng mẫu.
- init.sql         : tạo bảng products, vouchers, region_shipping + seed.
- products.csv     : dữ liệu sản phẩm dạng CSV.
- region-shipping.csv : phí ship theo khu vực.

Dùng nhanh:
- SQLite: sqlite3 shop.db < init.sql
- MySQL/Postgres: chạy script trong client; có thể điều chỉnh kiểu dữ liệu DATE nếu cần.

Ghi chú:
Bản demo Java không yêu cầu kết nối DB. Gói Database phục vụ yêu cầu nộp và mở rộng sau này.
