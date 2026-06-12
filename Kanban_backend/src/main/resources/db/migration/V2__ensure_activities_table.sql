-- Bảng activities có thể thiếu nếu DB được tạo từ bản V1 cũ / script thủ công chưa đầy đủ,
-- trong khi flyway_schema_history đã ghi nhận V1 → Flyway không chạy lại V1.
CREATE TABLE IF NOT EXISTS activities (
    id BIGSERIAL PRIMARY KEY,
    board_id BIGINT NOT NULL REFERENCES boards (id) ON DELETE CASCADE,
    card_id BIGINT REFERENCES cards (id) ON DELETE SET NULL,
    actor_user_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    type VARCHAR(64) NOT NULL,
    payload_json TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_activities_board ON activities (board_id);
CREATE INDEX IF NOT EXISTS idx_activities_card ON activities (card_id);
CREATE INDEX IF NOT EXISTS idx_activities_created ON activities (created_at);
