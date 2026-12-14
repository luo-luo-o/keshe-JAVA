package com.aisec.kb.service;

import com.aisec.kb.common.PageResult;
import com.aisec.kb.config.CacheService;
import com.aisec.kb.mapper.KbArticleMapper;
import com.aisec.kb.mapper.KbAttachmentMapper;
import com.aisec.kb.mapper.KbCommentMapper;
import com.aisec.kb.mapper.KbRiskCardMapper;
import com.aisec.kb.mapper.SysAuditLogMapper;
import com.aisec.kb.mapper.SysUserMapper;
import com.aisec.kb.model.entity.KbComment;
import com.aisec.kb.model.entity.SysAuditLog;
import com.aisec.kb.model.vo.DashboardStatsVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;

/**
 * 后台数据概览与操作审计日志服务
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final KbArticleMapper articleMapper;
    private final KbRiskCardMapper riskCardMapper;
    private final KbCommentMapper commentMapper;
    private final KbAttachmentMapper attachmentMapper;
    private final SysUserMapper userMapper;
    private final SysAuditLogMapper auditLogMapper;
    private final CacheService cacheService;

    /**
     * 获取后台首页统计概览（使用 Redis 缓存 5 分钟）
     */
    public DashboardStatsVO getStats() {
        DashboardStatsVO cached = cacheService.get(
                CacheService.KEY_DASHBOARD_STATS,
                new TypeReference<DashboardStatsVO>() {}
        );
        if (cached != null) {
            return cached;
        }

        DashboardStatsVO vo = new DashboardStatsVO();
        vo.setArticleCount(articleMapper.selectCount(null));
        vo.setRiskCardCount(riskCardMapper.selectCount(null));
        vo.setPendingCommentCount(commentMapper.selectCount(
                new LambdaQueryWrapper<KbComment>().eq(KbComment::getAuditStatus, 0)
        ));
        vo.setAttachmentCount(attachmentMapper.selectCount(null));
        vo.setUserCount(userMapper.selectCount(null));
        vo.setTotalViews(articleMapper.selectTotalViews());
        vo.setCategoryStats(articleMapper.selectCategoryArticleStats());
        vo.setRiskLevelStats(riskCardMapper.selectRiskLevelStats());

        cacheService.set(CacheService.KEY_DASHBOARD_STATS, vo, Duration.ofMinutes(5));
        return vo;
    }

    /**
     * 分页查询后台操作审计日志
     */
    public PageResult<SysAuditLog> pageAuditLogs(int pageNum, int pageSize, String module, String operatorName) {
        PageHelper.startPage(pageNum, pageSize);
        LambdaQueryWrapper<SysAuditLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(module)) {
            wrapper.like(SysAuditLog::getModule, module.trim());
        }
        if (StringUtils.hasText(operatorName)) {
            wrapper.like(SysAuditLog::getOperatorName, operatorName.trim());
        }
        wrapper.orderByDesc(SysAuditLog::getCreateTime, SysAuditLog::getId);
        List<SysAuditLog> list = auditLogMapper.selectList(wrapper);
        return PageResult.of(new PageInfo<>(list));
    }
}
