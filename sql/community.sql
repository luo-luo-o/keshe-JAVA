CREATE TABLE IF NOT EXISTS kb_activity (
    user_id BIGINT NOT NULL,
    article_id BIGINT NOT NULL,
    viewed_at DATETIME(6),
    liked_at DATETIME(6),
    PRIMARY KEY (user_id, article_id),
    KEY idx_like (article_id, liked_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

UPDATE kb_comment SET audit_status=1 WHERE audit_status=0;
