# Chạy toàn bộ hệ thống bằng Docker Compose

## 1. Chuẩn bị

Tại thư mục gốc dự án, tạo file `.env` từ mẫu:

```bash
cp .env.example .env
```

Thay các mật khẩu mặc định trong `.env` trước khi triển khai môi trường dùng chung hoặc production.

## 2. Build và khởi chạy

```bash
docker compose build
docker compose up -d
```

Theo dõi trạng thái:

```bash
docker compose ps
docker compose logs -f
```

Theo dõi riêng từng service:

```bash
docker compose logs -f eureka-server course-service enrollment-service
```

## 3. Địa chỉ truy cập

| Thành phần | Địa chỉ |
|---|---|
| Eureka Dashboard | http://localhost:8761 |
| Course Service | http://localhost:8081 |
| Course Swagger UI | http://localhost:8081/swagger-ui.html |
| Course OpenAPI | http://localhost:8081/api-docs |
| Enrollment Service | http://localhost:8082 |
| Enrollment Swagger UI | http://localhost:8082/swagger-ui.html |
| Enrollment OpenAPI | http://localhost:8082/api-docs |
| Course MySQL (host) | localhost:3307 |
| Enrollment MySQL (host) | localhost:3308 |

Các service giao tiếp nội bộ bằng tên service/container trên network `soa-network`, không dùng `localhost` để gọi lẫn nhau.

## 4. Seed data JSON

Các file seed nằm tại `data-source/` ở thư mục gốc:

- `users.json`
- `courses.json`
- `lessons.json`
- `submissions.json`
- `enrollments.json`

Hai service mount thư mục này ở chế độ chỉ đọc tại `/app/data-source`. Dữ liệu chỉ được import khi bảng tương ứng chưa có bản ghi. Mật khẩu trong `users.json` là mật khẩu mẫu dạng plaintext và được Course Service mã hóa BCrypt trước khi lưu database.

Nếu thay đổi JSON sau khi database đã được khởi tạo, dữ liệu sẽ không tự động ghi đè. Muốn tạo lại database sạch và import lại seed:

```bash
docker compose down
docker compose down -v
docker compose up -d --build
```

**Lưu ý:** `docker compose down -v` xóa dữ liệu database trong các named volumes, không chỉ xóa container. Không chạy lệnh này nếu cần giữ dữ liệu.

## 5. Dừng hệ thống

```bash
docker compose down
```

Lệnh trên giữ nguyên dữ liệu MySQL trong named volumes.
