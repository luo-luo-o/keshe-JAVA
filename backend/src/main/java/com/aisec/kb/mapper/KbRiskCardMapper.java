package com.aisec.kb.mapper;

import com.aisec.kb.model.entity.KbRiskCard;
import com.aisec.kb.model.vo.RiskCardVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface KbRiskCardMapper extends BaseMapper<KbRiskCard> {

    /**
     * 多条件查询风险卡片列表
     */
    List<RiskCardVO> selectRiskCardList(@Param("keyword") String keyword,
                                        @Param("categoryId") Long categoryId,
                                        @Param("riskLevel") String riskLevel,
                                        @Param("threatType") String threatType,
                                        @Param("articleId") Long articleId);

    /**
     * 按风险等级统计数量
     */
    List<Map<String, Object>> selectRiskLevelStats();
}
