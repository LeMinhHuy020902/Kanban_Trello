# Kanban Backend API
- Lê Minh Huy

REST API Kanban (workspace, board, list, card, collaboration, activity log). Stack: **Spring Boot 4**, Spring Security (JWT), JPA, PostgreSQL, Flyway, OpenAPI — dự án **Maven** (`mvnw` / `mvn`).

## Yêu cầu hệ thống

| Thành phần | Phiên bản / ghi chú |
|------------|---------------------|
| JDK | **25** |
| PostgreSQL | **16+** (hoặc tương thích JDBC) |
| Maven (tùy chọn) | Có thể chỉ dùng Maven Wrapper `mvnw` kèm repo |
| Docker (tùy chọn) | Chỉ cần khi chạy `verify` với Testcontainers |

## Cài đặt

### 1. Clone và vào thư mục backend

```powershell
cd Kanban_backend
```

### 2. Cài JDK 25

Đặt `JAVA_HOME` trỏ tới JDK 25 và đảm bảo `java -version` in ra phiên bản 25.

### 3. PostgreSQL — tạo database

Tạo database trùng với phần cuối của `DB_URL` (mặc định tên DB là `kanban`), và user/mật khẩu trùng `DB_USERNAME` / `DB_PASSWORD`.

Ví dụ với `psql` (điều chỉnh user mặc định của bạn):

```sql
CREATE DATABASE kanban;
```

Hoặc dùng script tham khảo trong thư mục `database/` của repo nếu bạn muốn xem/tùy biến schema (Flyway vẫn là nguồn migration chính khi chạy app).

## Biến môi trường

Ứng dụng đọc cấu hình từ `src/main/resources/application.yaml`; mỗi khóa quan trọng có thể ghi đè bằng biến môi trường (Spring relaxed binding).

| Biến | Mô tả | Mặc định (dev) |
|------|--------|----------------|
| `DB_URL` | JDBC URL PostgreSQL | `jdbc:postgresql://localhost:5432/kanban` |
| `DB_USERNAME` | User đăng nhập DB | `postgres` |
| `DB_PASSWORD` | Mật khẩu DB | `bon123` |
| `JWT_SECRET` | Khóa ký HS256; **production** nên dùng chuỗi ngẫu nhiên đủ dài (≥ 256 bit entropy khuyến nghị cho HS256) | Giá trị placeholder trong `application.yaml` |
| `JWT_EXPIRATION_MS` | Thời hạn JWT (milliseconds) | `86400000` (24 giờ) |
| `SERVER_PORT` | Cổng HTTP | `8080` |

### Windows PowerShell (phiên làm việc hiện tại)

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/kanban"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "mat_khau_cua_ban"
$env:JWT_SECRET = "thay-bang-chuoi-bi-mat-du-dai-cho-moi-truong-dev"
$env:SERVER_PORT = "8080"
```

Sau đó chạy `.\mvnw.cmd spring-boot:run` trong cùng cửa sổ terminal.

## Chạy dự án

1. Đảm bảo PostgreSQL đang chạy và database đã tạo.
2. (Khuyến nghị) Đặt `JWT_SECRET` và mật khẩu DB phù hợp môi trường của bạn.
3. Từ thư mục `Kanban_backend`:

```powershell
.\mvnw.cmd spring-boot:run
```

Nếu đã cài Maven toàn cục:

```powershell
mvn spring-boot:run
```

4. Kiểm tra:
   - API: `http://localhost:8080` (thay cổng nếu đổi `SERVER_PORT`)
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Lần đầu chạy, **Flyway** sẽ áp dụng migration vào database.

## Postman

| File | Mục đích |
|------|----------|
| [docs/POSTMAN.md](docs/POSTMAN.md) | Biến môi trường, JWT, import OpenAPI, bảng endpoint |
| [docs/POSTMAN-PASTE.md](docs/POSTMAN-PASTE.md) | **Tạo request bằng tay**: Method, URL, Headers, Body từng bước trong Postman |

Tóm tắt import OpenAPI: **Import** từ link `http://localhost:8080/v3/api-docs` khi server đã bật.

## Test

```powershell
.\mvnw.cmd verify
```

Integration tests dùng Testcontainers (cần Docker). Nếu không có Docker, `KanbanIntegrationTest` được bỏ qua (`disabledWithoutDocker = true`).

## ERD

Xem [docs/erd.md](docs/erd.md).
