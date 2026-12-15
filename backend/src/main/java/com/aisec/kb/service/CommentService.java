package com.aisec.kb.service;

import com.aisec.kb.common.ErrorCode;
import com.aisec.kb.common.PageResult;
import com.aisec.kb.config.CacheService;
import com.aisec.kb.exception.BusinessException;
import com.aisec.kb.mapper.KbArticleMapper;
import com.aisec.kb.mapper.KbCommentMapper;
import com.aisec.kb.model.dto.CommentAuditRequest;
import com.aisec.kb.model.dto.CommentCreateRequest;
import com.aisec.kb.model.entity.KbArticle;
import com.aisec.kb.model.entity.KbComment;
import com.aisec.kb.model.vo.CommentVO;
import com.aisec.kb.security.UserContext;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论与审核业务服务
 */
@Service
@RequiredArgsConstructor
public class CommentService {

    private final KbCommentMapper commentMapper;
    private final KbArticleMapper articleMapper;
    private final CacheService cacheService;

    /**
     * 前台查询文章下已审核通过的评论列表
     */
    public List<CommentVO> listApprovedByArticle(Long articleId) {
        return commentMapper.selectCommentList(articleId, null, 1);
    }

    /**
     * 前台发表评论（对内容执行 HTML XSS 转义，默认状态为 0-待审核）
     */
    public Long createComment(CommentCreateRequest req) {
        KbArticle article = articleMapper.selectById(req.getArticleId());
        if (article == null || article.getStatus() == null || article.getStatus() != 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在或尚未发布");
        }

        // XSS 安全防护：入库前对用户输入做 HTML 实体转义
        String safeContent = HtmlUtils.htmlEscape(req.getContent().trim());

        KbComment comment = new KbComment();
        comment.setArticleId(req.getArticleId());
        comment.setUserId(UserContext.getUserId());
        comment.setContent(safeContent);
        comment.setAuditStatus(0);
        commentMapper.insert(comment);

        cacheService.delete(CacheService.KEY_DASHBOARD_STATS);
        return comment.getId();
    }

    /**
     * 前台查询当前登录用户的历史评论及审核状态
     */
    public PageResult<CommentVO> pageMyComments(int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<CommentVO> list = commentMapper.selectCommentList(null, UserContext.getUserId(), null);
        return PageResult.of(new PageInfo<>(list));
    }

    /**
     * 后台分页查询评论（支持按审核状态筛选）
     */
    public PageResult<CommentVO> pageAdminComments(int pageNum, int pageSize, Integer auditStatus) {
        PageHelper.startPage(pageNum, pageSize);
        List<CommentVO> list = commentMapper.selectCommentList(null, null, auditStatus);
        return PageResult.of(new PageInfo<>(list));
    }

    /**
     * 后台管理员审核评论（通过/驳回）
     */
    public void auditComment(Long id, CommentAuditRequest req) {
        KbComment existing = commentMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评论不存在");
        }

        existing.setAuditStatus(req.getAuditStatus());
        existing.setAuditRemark(req.getAuditRemark());
        existing.setAuditorId(UserContext.getUserId());
        existing.setAuditTime(LocalDateTime.now());
        commentMapper.updateById(existing);

        cacheService.delete(CacheService.KEY_DASHBOARD_STATS);
    }
}
