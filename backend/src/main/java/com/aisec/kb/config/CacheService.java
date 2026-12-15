package com.aisec.kb.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

/**
 * Redis 缓存轻量封装工具
 * 说明：统一使用 JSON 字符串存储；若 Redis 暂不可用时自动降级回查数据库，避免影响核心功能演示。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CacheService {

    public static final String KEY_CATEGORIES = "aisec:categories";
    public static final String KEY_TAGS = "aisec:tags";
    public static final String KEY_DASHBOARD_STATS = "aisec:dashboard:stats";
    public static final String KEY_ARTICLE_DETAIL_PREFIX = "aisec:article:detail:";
    public static final String KEY_ARTICLE_VIEWS_HASH = "aisec:article:views";

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public <T> T get(String key, TypeReference<T> typeReference) {
        try {
            String json = stringRedisTemplate.opsForValue().get(key);
            if (json == null || json.isBlank()) {
                return null;
            }
            return objectMapper.readValue(json, typeReference);
        } catch (Exception ex) {
            log.warn("读取 Redis 缓存失败(key={}), 降级查库: {}", key, ex.getMessage());
            return null;
        }
    }

    public void set(String key, Object value, Duration ttl) {
        try {
            String json = objectMapper.writeValueAsString(value);
            stringRedisTemplate.opsForValue().set(key, json, ttl);
        } catch (Exception ex) {
            log.warn("写入 Redis 缓存失败(key={}): {}", key, ex.getMessage());
        }
    }

    public void delete(String... keys) {
        try {
            for (String key : keys) {
                stringRedisTemplate.delete(key);
            }
        } catch (Exception ex) {
            log.warn("删除 Redis 缓存失败: {}", ex.getMessage());
        }
    }

    /**
     * 累加文章浏览量到 Redis Hash，返回本次累加后的增量值；若 Redis 不可用返回 -1 触发直接写库
     */
    public long incrementArticleView(Long articleId) {
        try {
            Long delta = stringRedisTemplate.opsForHash()
                    .increment(KEY_ARTICLE_VIEWS_HASH, String.valueOf(articleId), 1L);
            return delta != null ? delta : 1L;
        } catch (Exception ex) {
            log.warn("Redis 浏览量累加失败(articleId={}): {}", articleId, ex.getMessage());
            return -1L;
        }
    }

    public Map<Object, Object> getAllBufferedViews() {
        try {
            return stringRedisTemplate.opsForHash().entries(KEY_ARTICLE_VIEWS_HASH);
        } catch (Exception ex) {
            log.warn("获取 Redis 浏览量缓冲失败: {}", ex.getMessage());
            return Collections.emptyMap();
        }
    }

    public void clearBufferedView(String articleIdField, long delta) {
        try {
            // 使用负增量扣减已刷库的浏览量，避免并发期间的新增浏览量丢失
            stringRedisTemplate.opsForHash().increment(KEY_ARTICLE_VIEWS_HASH, articleIdField, -delta);
        } catch (Exception ex) {
            log.warn("清理 Redis 浏览量缓冲失败: {}", ex.getMessage());
        }
    }
}
