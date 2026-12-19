package com.aisec.kb.model.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 后台数据概览统计视图对象
 */
@Data
public class DashboardStatsVO {

    private Long articleCount;
    private Long riskCardCount;
    private Long pendingArticleCount;
    private Long attachmentCount;
    private Long userCount;
    private Long totalViews;

    /** 各分类文章数量统计：[{name, count}] */
    private List<Map<String, Object>> categoryStats;

    /** 各风险等级数量统计：[{riskLevel, count}] */
    private List<Map<String, Object>> riskLevelStats;
}
