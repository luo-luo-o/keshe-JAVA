package com.aisec.kb.service;

import com.aisec.kb.common.ErrorCode;
import com.aisec.kb.common.PageResult;
import com.aisec.kb.config.CacheService;
import com.aisec.kb.exception.BusinessException;
import com.aisec.kb.mapper.KbRiskCardMapper;
import com.aisec.kb.model.dto.RiskCardSaveRequest;
import com.aisec.kb.model.entity.KbRiskCard;
import com.aisec.kb.model.vo.RiskCardVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 人工智能安全风险卡片业务服务
 */
@Service
@RequiredArgsConstructor
public class RiskCardService {

    private final KbRiskCardMapper riskCardMapper;
    private final CacheService cacheService;

    /**
     * 多条件分页查询风险卡片
     */
    public PageResult<RiskCardVO> pageRisks(int pageNum, int pageSize, String keyword,
                                            Long categoryId, String riskLevel, String threatType) {
        PageHelper.startPage(pageNum, pageSize);
        List<RiskCardVO> list = riskCardMapper.selectRiskCardList(keyword, categoryId, riskLevel, threatType, null);
        return PageResult.of(new PageInfo<>(list));
    }

    /**
     * 后台新增风险卡片
     */
    public Long createRisk(RiskCardSaveRequest req) {
        KbRiskCard entity = new KbRiskCard();
        copyProperties(req, entity);
        riskCardMapper.insert(entity);
        evictRelatedCaches(entity.getArticleId());
        return entity.getId();
    }

    /**
     * 后台修改风险卡片
     */
    public void updateRisk(Long id, RiskCardSaveRequest req) {
        KbRiskCard existing = riskCardMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "风险卡片不存在");
        }
        Long oldArticleId = existing.getArticleId();
        copyProperties(req, existing);
        riskCardMapper.updateById(existing);
        evictRelatedCaches(oldArticleId);
        evictRelatedCaches(existing.getArticleId());
    }

    /**
     * 后台删除风险卡片
     */
    public void deleteRisk(Long id) {
        KbRiskCard existing = riskCardMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "风险卡片不存在");
        }
        riskCardMapper.deleteById(id);
        evictRelatedCaches(existing.getArticleId());
    }

    private void copyProperties(RiskCardSaveRequest req, KbRiskCard target) {
        target.setArticleId(req.getArticleId());
        target.setCategoryId(req.getCategoryId());
        target.setRiskName(req.getRiskName().trim());
        target.setThreatType(req.getThreatType().trim());
        target.setRiskLevel(req.getRiskLevel().toUpperCase());
        target.setHarmDesc(req.getHarmDesc().trim());
        target.setMitigationDesc(req.getMitigationDesc().trim());
    }

    private void evictRelatedCaches(Long articleId) {
        cacheService.delete(CacheService.KEY_DASHBOARD_STATS);
        if (articleId != null) {
            cacheService.delete(CacheService.KEY_ARTICLE_DETAIL_PREFIX + articleId);
        }
    }
}
