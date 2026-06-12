# Postman — tạo request bằng tay

Tài liệu này dành cho người **tự tạo từng request** trong Postman (GET, POST, PATCH, PUT, DELETE): mở file, đọc từng mục, nhập **Method**, **URL**, **Headers**, **Body** vào giao diện Postman.

Không dùng Import cURL. Không bắt buộc import OpenAPI.

---

## Bước 0 — Chuẩn bị một lần

### 0.1. Chạy backend

Mặc định: `http://localhost:8080` (đổi nếu bạn set `SERVER_PORT` khác).

### 0.2. Tạo Collection

1. Postman → **Collections** → **+** → đặt tên ví dụ `Kanban API`.
2. Tab **Authorization** của Collection:
   - Type: **Bearer Token**
   - Token: `{{token}}`
3. Các request **Auth** (Register, Login) sẽ **ghi đè** thành **No Auth** (xem từng mục bên dưới).

### 0.3. Tạo Environment

Tạo Environment (ví dụ `Kanban Local`), thêm biến và **Initial / Current value**:

| Biến | Giá trị ban đầu | Ghi chú |
|------|-----------------|--------|
| `baseUrl` | `http://localhost:8080` | Host API |
| `token` | *(để trống)* | Điền sau Login/Register |
| `workspaceId` | *(để trống)* | Lấy từ response tạo workspace |
| `boardId` | *(để trống)* | Lấy từ response tạo board |
| `listId` | *(để trống)* | Lấy từ response tạo list |
| `cardId` | *(để trống)* | Lấy từ response tạo card |
| `userId` | *(để trống)* | ID thành viên / assignee |
| `commentId` | *(để trống)* | ID bình luận |
| `labelId` | *(để trống)* | ID nhãn |
| `itemId` | *(để trống)* | ID mục checklist |

Chọn Environment này ở góc phải trước khi gửi request.

### 0.4. Cách tạo một request trong Postman

Với mỗi mục **「Request」** bên dưới:

1. Trong Collection → **Add request** → đặt **tên** đúng cột *Tên request*.
2. Chọn **Method** (GET, POST, …).
3. Dán **URL** vào ô địa chỉ.
4. Tab **Headers**: thêm từng dòng (nếu có).
5. Tab **Body** → **raw** → **JSON**: dán JSON (chỉ với POST / PATCH / PUT có body).
6. Tab **Authorization**: để kế thừa Collection, hoặc **No Auth** nếu mục ghi *Không cần token*.
7. **Send** → ghi lại ID cần thiết vào Environment (cột *Sau khi gọi*).

**Lưu token sau Login / Register (tùy chọn):** tab **Tests** của request Login hoặc Register:

```javascript
if (pm.response.code === 200) {
  const json = pm.response.json();
  if (json.token) pm.environment.set("token", json.token);
}
```

---

## Thứ tự gọi gợi ý

```
Auth: Register hoặc Login → Me
→ Workspace (tạo + mời thành viên)
→ Board → List → Card
→ Collaboration (Comments, Checklist, Labels, Assignees)
→ Activity (xem lịch sử)
→ Stats (xem báo cáo)
```

Thứ tự các nhóm trong collection: **Auth → Workspace → Board → List → Card → Collaboration → Activity → Stats**.

---

## 1. Auth

Mỗi request: **Authorization** = **No Auth** (ghi đè Collection).

---

### Request: Register

| | |
|---|---|
| **Tên request** | `Auth - Register` |
| **Method** | `POST` |
| **URL** | `{{baseUrl}}/api/auth/register` |
| **Headers** | `Content-Type` = `application/json` |
| **Body (raw → JSON)** | xem khối JSON bên dưới |
| **Sau khi gọi** | Copy `token` → biến `token` (hoặc dùng Tests ở trên) |

```json
{
  "email": "user@example.com",
  "password": "password12",
  "displayName": "Người dùng thử"
}
```

---

### Request: Login

| | |
|---|---|
| **Tên request** | `Auth - Login` |
| **Method** | `POST` |
| **URL** | `{{baseUrl}}/api/auth/login` |
| **Headers** | `Content-Type` = `application/json` |
| **Body (raw → JSON)** | |

```json
{
  "email": "user@example.com",
  "password": "password12"
}
```

| **Sau khi gọi** | `token` từ JSON `{ "token": "..." }` |

---

### Request: Get current user

Kế thừa **Bearer Token** `{{token}}` từ Collection.

| | |
|---|---|
| **Tên request** | `Auth - Me` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/me` |
| **Headers** | *(không thêm; dùng Authorization Collection)* |
| **Body** | *(không)* |

---

## 2. Workspace

---

### Request: List workspaces

| **Tên request** | `Workspace - List` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/workspaces` |

---

### Request: Create workspace

| **Tên request** | `Workspace - Create` |
| **Method** | `POST` |
| **URL** | `{{baseUrl}}/api/workspaces` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "name": "Workspace của tôi"
}
```

| **Sau khi gọi** | `id` → `workspaceId` |

---

### Request: Get workspace

| **Tên request** | `Workspace - Get` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/workspaces/{{workspaceId}}` |

---

### Request: Update workspace

| **Tên request** | `Workspace - Update` |
| **Method** | `PATCH` |
| **URL** | `{{baseUrl}}/api/workspaces/{{workspaceId}}` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "name": "Tên workspace mới"
}
```

---

### Request: Delete workspace

| **Tên request** | `Workspace - Delete` |
| **Method** | `DELETE` |
| **URL** | `{{baseUrl}}/api/workspaces/{{workspaceId}}` |

---

### Request: List members

| **Tên request** | `Workspace - List members` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/workspaces/{{workspaceId}}/members` |

---

### Request: Invite member

| **Tên request** | `Workspace - Invite member` |
| **Method** | `POST` |
| **URL** | `{{baseUrl}}/api/workspaces/{{workspaceId}}/members` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "email": "teammate@example.com",
  "role": "MEMBER"
}
```

`role`: `ADMIN` hoặc `MEMBER` (có thể bỏ `role` tùy server).

---

### Request: Update member role

| **Tên request** | `Workspace - Update member role` |
| **Method** | `PATCH` |
| **URL** | `{{baseUrl}}/api/workspaces/{{workspaceId}}/members/{{userId}}` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "role": "ADMIN"
}
```

---

### Request: Remove member

| **Tên request** | `Workspace - Remove member` |
| **Method** | `DELETE` |
| **URL** | `{{baseUrl}}/api/workspaces/{{workspaceId}}/members/{{userId}}` |

---

## 3. Board

---

### Request: List boards

| **Tên request** | `Board - List` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/workspaces/{{workspaceId}}/boards` |

---

### Request: Create board

| **Tên request** | `Board - Create` |
| **Method** | `POST` |
| **URL** | `{{baseUrl}}/api/workspaces/{{workspaceId}}/boards` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "name": "Sprint 1",
  "description": "Mô tả board"
}
```

| **Sau khi gọi** | `id` → `boardId` |

---

### Request: Get board

| **Tên request** | `Board - Get` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}` |

---

### Request: Update board

| **Tên request** | `Board - Update` |
| **Method** | `PATCH` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "name": "Sprint 1",
  "description": "Cập nhật mô tả",
  "archived": false
}
```

---

### Request: Delete board

| **Tên request** | `Board - Delete` |
| **Method** | `DELETE` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}` |

---

## 4. List (cột trên board)

---

### Request: List columns

| **Tên request** | `List - List` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}/lists` |

---

### Request: Create column

| **Tên request** | `List - Create` |
| **Method** | `POST` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}/lists` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "title": "Việc cần làm"
}
```

| **Sau khi gọi** | `id` → `listId` |

---

### Request: Reorder columns

| **Tên request** | `List - Reorder` |
| **Method** | `PATCH` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}/lists/reorder` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "orderedListIds": [3, 1, 2]
}
```

Thay số trong mảng bằng `listId` thật trên board.

---

### Request: Update column

| **Tên request** | `List - Update` |
| **Method** | `PATCH` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}/lists/{{listId}}` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "title": "Đang làm"
}
```

---

### Request: Delete column

| **Tên request** | `List - Delete` |
| **Method** | `DELETE` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}/lists/{{listId}}` |

---

## 5. Card

---

### Request: List / filter cards

| **Tên request** | `Card - List` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}/cards` |

**Query (Params, tùy chọn):**

| Key | Ví dụ |
|-----|--------|
| `assigneeId` | `1` |
| `labelId` | `1` |
| `q` | `task` |
| `dueStatus` | `OVERDUE` hoặc `DUE_SOON` |

---

### Request: Create card

| **Tên request** | `Card - Create` |
| **Method** | `POST` |
| **URL** | `{{baseUrl}}/api/lists/{{listId}}/cards` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "title": "Nhiệm vụ mẫu",
  "description": "Chi tiết",
  "dueDate": "2026-05-20T12:00:00Z"
}
```

`dueDate` có thể `null` hoặc bỏ trường.

| **Sau khi gọi** | `id` → `cardId` |

---

### Request: Get card

| **Tên request** | `Card - Get` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/cards/{{cardId}}` |

---

### Request: Update card

| **Tên request** | `Card - Update` |
| **Method** | `PATCH` |
| **URL** | `{{baseUrl}}/api/cards/{{cardId}}` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "title": "Nhiệm vụ mẫu",
  "description": "Cập nhật",
  "dueDate": null,
  "status": "OPEN"
}
```

`status`: `OPEN` hoặc `DONE`.

---

### Request: Delete card

| **Tên request** | `Card - Delete` |
| **Method** | `DELETE` |
| **URL** | `{{baseUrl}}/api/cards/{{cardId}}` |

---

### Request: Move card

| **Tên request** | `Card - Move` |
| **Method** | `PATCH` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}/cards/{{cardId}}/move` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "targetListId": 2,
  "beforeCardId": null,
  "afterCardId": 15
}
```

Điền `targetListId` / `beforeCardId` / `afterCardId` bằng ID thật (hoặc dùng `{{listId}}` nếu đã set biến).

---

## 6. Collaboration

### Comments

| Tên request | Method | URL |
|-------------|--------|-----|
| `Comment - List` | GET | `{{baseUrl}}/api/cards/{{cardId}}/comments` |
| `Comment - Create` | POST | `{{baseUrl}}/api/cards/{{cardId}}/comments` |
| `Comment - Update` | PATCH | `{{baseUrl}}/api/comments/{{commentId}}` |
| `Comment - Delete` | DELETE | `{{baseUrl}}/api/comments/{{commentId}}` |

**Create / Update** — Header `Content-Type: application/json`, Body:

```json
{
  "body": "Nội dung bình luận"
}
```

| **Sau khi Create** | `id` → `commentId` |

---

### Checklist

| Tên request | Method | URL |
|-------------|--------|-----|
| `Checklist - List` | GET | `{{baseUrl}}/api/cards/{{cardId}}/checklist-items` |
| `Checklist - Create` | POST | `{{baseUrl}}/api/cards/{{cardId}}/checklist-items` |
| `Checklist - Update` | PATCH | `{{baseUrl}}/api/checklist-items/{{itemId}}` |
| `Checklist - Delete` | DELETE | `{{baseUrl}}/api/checklist-items/{{itemId}}` |

**Create / Update** — Body:

```json
{
  "title": "Bước 1",
  "done": false
}
```

| **Sau khi Create** | `id` → `itemId` |

---

### Labels

| Tên request | Method | URL |
|-------------|--------|-----|
| `Label - List` | GET | `{{baseUrl}}/api/boards/{{boardId}}/labels` |
| `Label - Create` | POST | `{{baseUrl}}/api/boards/{{boardId}}/labels` |
| `Label - Update` | PATCH | `{{baseUrl}}/api/labels/{{labelId}}` |
| `Label - Delete` | DELETE | `{{baseUrl}}/api/labels/{{labelId}}` |
| `Label - Add to card` | POST | `{{baseUrl}}/api/cards/{{cardId}}/labels/{{labelId}}` |
| `Label - Remove from card` | DELETE | `{{baseUrl}}/api/cards/{{cardId}}/labels/{{labelId}}` |

**Create / Update** — Body:

```json
{
  "name": "urgent",
  "color": "#ff0000"
}
```

| **Sau khi Create** | `id` → `labelId` |

**Add to card / Remove from card:** không body.

---

### Assignees

| | |
|---|---|
| **Tên request** | `Card - Replace assignees` |
| **Method** | `PUT` |
| **URL** | `{{baseUrl}}/api/cards/{{cardId}}/assignees` |
| **Headers** | `Content-Type` = `application/json` |

```json
{
  "userIds": [1, 2]
}
```

---

## 7. Activity

---

### Request: Board activities

| **Tên request** | `Activity - Board` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}/activities` |

**Query gợi ý:**

| Key | Ví dụ |
|-----|--------|
| `page` | `0` |
| `size` | `20` |
| `sort` | `createdAt,desc` |

---

### Request: Card activities

| **Tên request** | `Activity - Card` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/cards/{{cardId}}/activities` |

Query: `page`, `size`, `sort` (tương tự trên).

---

## 8. Stats

---

### Request: Workspace stats

| **Tên request** | `Stats - Workspace` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/workspaces/{{workspaceId}}/stats` |

**Query (Params, tùy chọn):**

| Key | Ví dụ |
|-----|--------|
| `from` | `2026-05-01T00:00:00Z` |
| `to` | `2026-05-31T23:59:59Z` |

---

### Request: Board stats

| **Tên request** | `Stats - Board` |
| **Method** | `GET` |
| **URL** | `{{baseUrl}}/api/boards/{{boardId}}/stats` |

Query tùy chọn: `from`, `to` (ISO-8601 datetime).

---

## Bảng enum (nhập vào Body / Query)

| Trường | Giá trị hợp lệ |
|--------|----------------|
| `role` (workspace member) | `ADMIN`, `MEMBER` |
| `status` (card) | `OPEN`, `DONE` |
| `dueStatus` (query lọc card) | `OVERDUE`, `DUE_SOON` |

---

## Ghi chú

- Mọi request (trừ Auth) dùng **Bearer** `{{token}}` qua Collection.
- Nếu **401**: đăng nhập lại, cập nhật `token`.
- Import tự động từ OpenAPI: [POSTMAN.md](POSTMAN.md).
