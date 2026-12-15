package com.aisec.kb.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 风险卡片视图对象（附带分类名和关联文章标题）
 */
@Data
public class RiskCardVO {

    private Long id;
    private Long articleId;
    private String articleTitle;
    private Long categoryId;
    private String categoryName;
    private String riskName;
    private String threatType;
    private String riskLevel;
    private String harmDesc;
    private String mitigationDesc;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
