package com.aisec.kb.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 安全风险卡片实体（对应 kb_risk_card）
 */
@Data
@TableName("kb_risk_card")
public class KbRiskCard {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long articleId;
    private Long categoryId;
    private String riskName;
    private String threatType;
    /** 风险等级：LOW / MEDIUM / HIGH / CRITICAL */
    private String riskLevel;
    private String harmDesc;
    private String mitigationDesc;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
