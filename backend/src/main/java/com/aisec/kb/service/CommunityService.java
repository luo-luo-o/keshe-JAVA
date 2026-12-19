package com.aisec.kb.service;

import com.aisec.kb.common.ErrorCode;
import com.aisec.kb.exception.BusinessException;
import com.aisec.kb.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CommunityService {
    private final JdbcTemplate db;

    public void recordView(Long user, Long article) {
        db.update("""
            INSERT INTO kb_activity(user_id,article_id,viewed_at) VALUES(?,?,NOW(6))
            ON DUPLICATE KEY UPDATE viewed_at=NOW(6)
            """, user, article);
    }

    public Map<String,Object> profile(Long id) {
        var users = db.queryForList("SELECT id,nickname,role FROM sys_user WHERE id=?", id);
        if (users.isEmpty()) throw new BusinessException(ErrorCode.NOT_FOUND);
        var result = users.get(0);
        boolean own = id.equals(UserContext.getUserId());
        result.put("own", own);
        result.put("articles", db.queryForList("""
            SELECT id,title,status,create_time AS eventTime FROM kb_article
            WHERE author_id=? AND is_deleted=0 AND (status=1 OR ?)
            ORDER BY create_time DESC,id DESC
            """, id, own));
        if (own) {
            result.put("views", recent(id, false));
            result.put("likes", recent(id, true));
        }
        return result;
    }

    private List<Map<String,Object>> recent(Long user, boolean likes) {
        String time = likes ? "b.liked_at" : "b.viewed_at";
        return db.queryForList("""
            SELECT a.id,a.title,a.status,%1$s AS eventTime FROM kb_activity b
            JOIN kb_article a ON a.id=b.article_id
            WHERE b.user_id=? AND a.status=1 AND a.is_deleted=0 AND %1$s IS NOT NULL
            ORDER BY %1$s DESC LIMIT 30
            """.formatted(time), user);
    }

    public Map<String,Object> likes(Long id) {
        return db.queryForMap("""
            SELECT COUNT(*) AS total, COUNT(CASE WHEN user_id=? THEN 1 END) AS mine
            FROM kb_activity WHERE article_id=? AND liked_at IS NOT NULL
            """, UserContext.getUserId(), id);
    }

    public Map<String,Object> setLike(Long id, boolean liked) {
        Long user = UserContext.getUserId();
        if (liked) {
            db.update("""
                INSERT INTO kb_activity(user_id,article_id,liked_at)
                SELECT ?,id,NOW(6) FROM kb_article WHERE id=? AND status=1 AND is_deleted=0
                ON DUPLICATE KEY UPDATE liked_at=COALESCE(liked_at,NOW(6))
                """, user, id);
        } else {
            db.update("UPDATE kb_activity SET liked_at=NULL WHERE user_id=? AND article_id=?", user, id);
        }
        return likes(id);
    }

    public List<Map<String,Object>> alerts() {
        return db.queryForList("""
            SELECT r.id,r.risk_name AS name,r.risk_level AS level,r.create_time AS eventTime,
                   a.id AS articleId,r.harm_desc AS harm,r.mitigation_desc AS mitigation
            FROM kb_risk_card r LEFT JOIN kb_article a
              ON r.article_id=a.id AND a.status=1 AND a.is_deleted=0
            WHERE r.risk_level IN ('HIGH','CRITICAL')
              AND r.create_time BETWEEN NOW() - INTERVAL 1 MONTH AND NOW()
            ORDER BY r.create_time DESC,r.id DESC LIMIT 2
            """);
    }
}
