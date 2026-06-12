# Hướng dẫn Postman — Kanban Backend API

Tài liệu này giúp bạn gọi API trong Postman: cấu hình biến, xác thực JWT, import OpenAPI và ví dụ body.

## 1. Biến môi trường trong Postman

Tạo một **Environment** (ví dụ `Kanban Local`) với các biến sau:

| Biến Postman | Giá trị ví dụ | Ghi chú |
|--------------|---------------|---------|
| `baseUrl` | `http://localhost:8080` | Khớp `SERVER_PORT` (mặc định 8080) |
| `token` | *(để trống ban đầu)* | JWT sau khi đăng nhập / đăng ký |

**URL đầy đủ:** mọi endpoint REST dùng tiền tố `{{baseUrl}}/api/...`.

## 2. Import collection từ OpenAPI (khuyến nghị)

1. Chạy backend (`spring-boot:run`).
2. Trong Postman: **Import** → tab **Link**.
3. Dán: `http://localhost:8080/v3/api-docs` (hoặc `{{baseUrl}}/v3/api-docs` nếu Postman cho phép biến tại bước import — thường dùng URL tĩnh lần đầu).
4. Postman sinh collection theo schema OpenAPI 3; sau đó gán Environment `baseUrl` cho collection nếu cần.

Swagger UI (duyệt tài liệu tương tác): `http://localhost:8080/swagger-ui.html`

## 3. Header Authorization (JWT)

Các route ngoài `/api/auth/**` và tài liệu Swagger/OpenAPI đều cần đăng nhập.

- **Header:** `Authorization`
- **Giá trị:** `Bearer {{token}}`

Trong Postman có thể cấu hình ở cấp **Collection** → tab **Authorization** → Type **Bearer Token** → Token `{{token}}`.

### Script lưu token sau Login / Register

Ở request **POST** `/api/auth/login` hoặc `/api/auth/register`, tab **Tests**:

```javascript
if (pm.response.code === 200) {
  const json = pm.response.json();
  if (json.token) {
    pm.environment.set("token", json.token);
  }
}
```

Sau đó các request khác dùng chung biến `token`.

## 4. Endpoint tham khảo

**Không cần JWT**

| Method | Path |
|--------|------|
| POST | `/api/auth/register` |
| POST | `/api/auth/login` |

**Cần JWT** — header `Authorization: Bearer {{token}}`

### Auth — body mẫu

**POST** `/api/auth/register`

```json
{
  "email": "user@example.com",
  "password": "password12",
  "displayName": "Người dùng thử"
}
```

**POST** `/api/auth/login`

```json
{
  "email": "user@example.com",
  "password": "password12"
}
```

Phản hồi: `{ "token": "..." }`.

### Người dùng hiện tại

| Method | Path |
|--------|------|
| GET | `/api/me` |

### Workspace

| Method | Path |
|--------|------|
| GET | `/api/workspaces` |
| POST | `/api/workspaces` |
| GET | `/api/workspaces/{{workspaceId}}` |
| PATCH | `/api/workspaces/{{workspaceId}}` |
| DELETE | `/api/workspaces/{{workspaceId}}` |
| GET | `/api/workspaces/{{workspaceId}}/members` |
| POST | `/api/workspaces/{{workspaceId}}/members` |
| PATCH | `/api/workspaces/{{workspaceId}}/members/{{userId}}` |
| DELETE | `/api/workspaces/{{workspaceId}}/members/{{userId}}` |

**POST** `/api/workspaces` — body:

```json
{ "name": "Workspace của tôi" }
```

**PATCH** `/api/workspaces/{{workspaceId}}` — body:

```json
{ "name": "Tên mới" }
```

**POST** `/api/workspaces/{{workspaceId}}/members` — body (`role` có thể bỏ; mặc định theo server):

```json
{
  "email": "teammate@example.com",
  "role": "MEMBER"
}
```

Giá trị `role`: `ADMIN` hoặc `MEMBER`.

**PATCH** `.../members/{{userId}}` — body:

```json
{ "role": "ADMIN" }
```

### Board

| Method | Path |
|--------|------|
| GET | `/api/workspaces/{{workspaceId}}/boards` |
| POST | `/api/workspaces/{{workspaceId}}/boards` |
| GET | `/api/boards/{{boardId}}` |
| PATCH | `/api/boards/{{boardId}}` |
| DELETE | `/api/boards/{{boardId}}` |

**POST** board — body:

```json
{
  "name": "Sprint 1",
  "description": "Mô tả tùy chọn"
}
```

**PATCH** board — body:

```json
{
  "name": "Sprint 1",
  "description": "Cập nhật",
  "archived": false
}
```

### Danh sách (list) trên board

| Method | Path |
|--------|------|
| GET | `/api/boards/{{boardId}}/lists` |
| POST | `/api/boards/{{boardId}}/lists` |
| PATCH | `/api/boards/{{boardId}}/lists/reorder` |
| PATCH | `/api/boards/{{boardId}}/lists/{{listId}}` |
| DELETE | `/api/boards/{{boardId}}/lists/{{listId}}` |

**POST** — body:

```json
{ "title": "Việc cần làm" }
```

**PATCH** `.../lists/{{listId}}` — body:

```json
{ "title": "Đang làm" }
```

**PATCH** `.../lists/reorder` — body:

```json
{ "orderedListIds": [3, 1, 2] }
```

### Thẻ (card)

| Method | Path |
|--------|------|
| GET | `/api/boards/{{boardId}}/cards` |
| POST | `/api/lists/{{listId}}/cards` |
| GET | `/api/cards/{{cardId}}` |
| PATCH | `/api/cards/{{cardId}}` |
| DELETE | `/api/cards/{{cardId}}` |
| PATCH | `/api/boards/{{boardId}}/cards/{{cardId}}/move` |

**GET** `/api/boards/{{boardId}}/cards` — query tùy chọn:

- `assigneeId` — long
- `labelId` — long
- `q` — chuỗi tìm kiếm
- `dueStatus` — `OVERDUE` hoặc `DUE_SOON`

**POST** card — body:

```json
{
  "title": "Nhiệm vụ mẫu",
  "description": "Chi tiết",
  "dueDate": "2026-05-20T12:00:00Z"
}
```

(`dueDate` có thể `null` hoặc bỏ.)

**PATCH** card — body:

```json
{
  "title": "Nhiệm vụ mẫu",
  "description": "Cập nhật",
  "dueDate": null,
  "status": "OPEN"
}
```

`status`: `OPEN` hoặc `DONE`.

**PATCH** move — body:

```json
{
  "targetListId": 2,
  "beforeCardId": null,
  "afterCardId": 15
}
```

### Cộng tác (comments, checklist, labels, assignees)

| Method | Path |
|--------|------|
| GET | `/api/cards/{{cardId}}/comments` |
| POST | `/api/cards/{{cardId}}/comments` |
| PATCH | `/api/comments/{{commentId}}` |
| DELETE | `/api/comments/{{commentId}}` |
| GET | `/api/cards/{{cardId}}/checklist-items` |
| POST | `/api/cards/{{cardId}}/checklist-items` |
| PATCH | `/api/checklist-items/{{itemId}}` |
| DELETE | `/api/checklist-items/{{itemId}}` |
| GET | `/api/boards/{{boardId}}/labels` |
| POST | `/api/boards/{{boardId}}/labels` |
| PATCH | `/api/labels/{{labelId}}` |
| DELETE | `/api/labels/{{labelId}}` |
| POST | `/api/cards/{{cardId}}/labels/{{labelId}}` |
| DELETE | `/api/cards/{{cardId}}/labels/{{labelId}}` |
| PUT | `/api/cards/{{cardId}}/assignees` |

**POST** comment — body:

```json
{ "body": "Nội dung bình luận" }
```

**PATCH** comment — body:

```json
{ "body": "Đã sửa nội dung" }
```

**POST/PATCH** checklist item — body:

```json
{
  "title": "Bước 1",
  "done": false
}
```

**POST/PATCH** label — body:

```json
{
  "name": "urgent",
  "color": "#ff0000"
}
```

**PUT** assignees — body:

```json
{ "userIds": [1, 2] }
```

### Hoạt động (activity) — phân trang Spring Data

| Method | Path |
|--------|------|
| GET | `/api/boards/{{boardId}}/activities` |
| GET | `/api/cards/{{cardId}}/activities` |

Query phổ biến: `page` (0-based), `size`, `sort` (ví dụ `sort=createdAt,desc` — tên field lấy theo schema API/OpenAPI).

### Thống kê (stats)

| Method | Path |
|--------|------|
| GET | `/api/workspaces/{{workspaceId}}/stats` |
| GET | `/api/boards/{{boardId}}/stats` |

Query tùy chọn cho cả hai endpoint: `from`, `to` (ISO-8601 datetime, ví dụ `2026-05-01T00:00:00Z`).

## 5. Lưu ý nhanh

- **Content-Type:** `application/json` cho body JSON.
- Nếu nhận **401**, kiểm tra token hết hạn (`JWT_EXPIRATION_MS`) hoặc `JWT_SECRET` đổi giữa các lần chạy (token cũ sẽ không hợp lệ).
- ID (`workspaceId`, `boardId`, …) lấy từ phản hồi JSON của các bước tạo trước; có thể lưu thêm biến Postman qua Tests tương tự `token`.

Muốn **tự tạo từng GET/POST… trong Postman** (không import): xem [POSTMAN-PASTE.md](POSTMAN-PASTE.md).
