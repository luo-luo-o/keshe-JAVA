package com.aisec.kb.service;

import com.aisec.kb.common.ErrorCode;
import com.aisec.kb.common.PageResult;
import com.aisec.kb.config.CacheService;
import com.aisec.kb.exception.BusinessException;
import com.aisec.kb.mapper.KbArticleMapper;
import com.aisec.kb.mapper.KbArticleTagMapper;
import com.aisec.kb.mapper.KbAttachmentMapper;
import com.aisec.kb.mapper.KbRiskCardMapper;
import com.aisec.kb.mapper.KbTagMapper;
import com.aisec.kb.model.dto.ArticleSaveRequest;
import com.aisec.kb.model.entity.KbArticle;
import com.aisec.kb.model.entity.KbArticleTag;
import com.aisec.kb.model.entity.KbAttachment;
import com.aisec.kb.model.vo.ArticleDetailVO;
import com.aisec.kb.model.vo.ArticleListVO;
import com.aisec.kb.security.UserContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * 知识文章业务服务
 * 包含：多条件分页检索、详情查询（Redis 缓存 + 浏览量缓冲定时刷库）、后台事务增删改
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleService {

    private final KbArticleMapper articleMapper;
    private final KbTagMapper tagMapper;
    private final KbArticleTagMapper articleTagMapper;
    private final KbRiskCardMapper riskCardMapper;
    private final KbAttachmentMapper attachmentMapper;
    private final CacheService cacheService;

    /**
     * 分页查询文章列表（不查 content 字段）
     */
    public PageResult<ArticleListVO> pageArticles(int pageNum, int pageSize, String keyword,
                                                  Long categoryId, List<Long> tagIds, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<ArticleListVO> list = articleMapper.selectArticleList(keyword, categoryId, tagIds, status);
        PageInfo<ArticleListVO> pageInfo = new PageInfo<>(list);

        // 为每篇文章填充标签列表（当前页通常 10 条以内，逻辑直观清晰）
        for (ArticleListVO item : list) {
            item.setTags(tagMapper.selectTagsByArticleId(item.getId()));
        }
        return PageResult.of(pageInfo);
    }

    /**
     * 前台获取文章详情（含标签、关联风险卡片、关联附件；浏览量走 Redis 缓冲）
     */
    public ArticleDetailVO getPortalDetail(Long id) {
        String cacheKey = CacheService.KEY_ARTICLE_DETAIL_PREFIX + id;
        ArticleDetailVO detail = cacheService.get(cacheKey, new TypeReference<ArticleDetailVO>() {});

        if (detail == null) {
            detail = articleMapper.selectArticleDetail(id, true);
            if (detail == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在或未发布");
            }
            fillArticleRelations(detail);
            cacheService.set(cacheKey, detail, Duration.ofMinutes(10));
        }

        // 浏览量优先累加到 Redis Hash，若 Redis 不可用则直接写库
        long delta = cacheService.incrementArticleView(id);
        if (delta > 0) {
            detail.setViewCount((detail.getViewCount() == null ? 0L : detail.getViewCount()) + delta);
        } else {
            articleMapper.incrementViewCount(id, 1L);
            detail.setViewCount((detail.getViewCount() == null ? 0L : detail.getViewCount()) + 1L);
        }
        return detail;
    }

    /**
     * 后台获取文章详情（用于编辑页回显，包含草稿）
     */
    public ArticleDetailVO getAdminDetail(Long id) {
        ArticleDetailVO detail = articleMapper.selectArticleDetail(id, false);
        if (detail == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        fillArticleRelations(detail);
        return detail;
    }

    private void fillArticleRelations(ArticleDetailVO detail) {
        Long id = detail.getId();
        detail.setTags(tagMapper.selectTagsByArticleId(id));
        detail.setRiskCards(riskCardMapper.selectRiskCardList(null, null, null, null, id));
        detail.setAttachments(attachmentMapper.selectList(
                new LambdaQueryWrapper<KbAttachment>()
                        .eq(KbAttachment::getArticleId, id)
                        .orderByDesc(KbAttachment::getCreateTime)
        ));
    }

    /**
     * 后台新增文章（事务同步标签关联与附件绑定）
     */
    @Transactional(rollbackFor = Exception.class)
    public Long createArticle(ArticleSaveRequest req) {
        KbArticle article = new KbArticle();
        article.setTitle(req.getTitle().trim());
        article.setCategoryId(req.getCategoryId());
        article.setSummary(req.getSummary());
        article.setContent(req.getContent());
        article.setAuthorId(UserContext.getUserId());
        article.setViewCount(0L);
        article.setStatus(req.getStatus() != null ? req.getStatus() : 1);
        articleMapper.insert(article);

        syncArticleTags(article.getId(), req.getTagIds());
        syncArticleAttachments(article.getId(), req.getAttachmentIds());

        evictArticleCaches(article.getId());
        return article.getId();
    }

    /**
     * 后台修改文章（事务同步标签关联与附件绑定）
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateArticle(Long id, ArticleSaveRequest req) {
        KbArticle existing = articleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }

        existing.setTitle(req.getTitle().trim());
        existing.setCategoryId(req.getCategoryId());
        existing.setSummary(req.getSummary());
        existing.setContent(req.getContent());
        if (req.getStatus() != null) {
            existing.setStatus(req.getStatus());
        }
        articleMapper.updateById(existing);

        syncArticleTags(id, req.getTagIds());
        syncArticleAttachments(id, req.getAttachmentIds());

        evictArticleCaches(id);
    }

    /**
     * 后台逻辑删除文章
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteArticle(Long id) {
        KbArticle existing = articleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        articleMapper.deleteById(id);
        articleTagMapper.delete(new LambdaQueryWrapper<KbArticleTag>().eq(KbArticleTag::getArticleId, id));
        evictArticleCaches(id);
    }

    private void syncArticleTags(Long articleId, List<Long> tagIds) {
        articleTagMapper.delete(new LambdaQueryWrapper<KbArticleTag>().eq(KbArticleTag::getArticleId, articleId));
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        for (Long tagId : tagIds.stream().distinct().toList()) {
            articleTagMapper.insert(new KbArticleTag(null, articleId, tagId));
        }
    }

    private void syncArticleAttachments(Long articleId, List<Long> attachmentIds) {
        if (attachmentIds == null) {
            return;
        }
        // 先解除原先绑定在该文章上的附件（变为公共/未绑定状态）
        attachmentMapper.update(null, new LambdaUpdateWrapper<KbAttachment>()
                .eq(KbAttachment::getArticleId, articleId)
                .set(KbAttachment::getArticleId, null));
        // 再绑定当前选中的附件
        if (!attachmentIds.isEmpty()) {
            attachmentMapper.update(null, new LambdaUpdateWrapper<KbAttachment>()
                    .in(KbAttachment::getId, attachmentIds)
                    .set(KbAttachment::getArticleId, articleId));
        }
    }

    public void evictArticleCaches(Long articleId) {
        cacheService.delete(
                CacheService.KEY_ARTICLE_DETAIL_PREFIX + articleId,
                CacheService.KEY_DASHBOARD_STATS
        );
    }

    /**
     * 定时任务：每 60 秒将 Redis 中缓冲的文章浏览量增量刷写回 MySQL
     */
    @Scheduled(fixedDelay = 60000)
    public void flushArticleViewsToDb() {
        Map<Object, Object> entries = cacheService.getAllBufferedViews();
        if (entries.isEmpty()) {
            return;
        }
        for (Map.Entry<Object, Object> entry : entries.entrySet()) {
            try {
                String field = String.valueOf(entry.getKey());
                long delta = Long.parseLong(String.valueOf(entry.getValue()));
                if (delta > 0) {
                    Long articleId = Long.valueOf(field);
                    articleMapper.incrementViewCount(articleId, delta);
                    cacheService.clearBufferedView(field, delta);
                    cacheService.delete(CacheService.KEY_ARTICLE_DETAIL_PREFIX + articleId);
                }
            } catch (Exception ex) {
                log.warn("定时刷写文章浏览量失败: {}", ex.getMessage());
            }
        }
    }
}
