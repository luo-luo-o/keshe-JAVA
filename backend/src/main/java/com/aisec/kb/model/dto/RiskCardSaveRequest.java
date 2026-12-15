package com.aisec.kb.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 后台新增/编辑风险卡片请求参数
 */
@Data
public class RiskCardSaveRequest {

    /** 关联文章ID（可选） */
    private Long articleId;

    @NotNull(message = "所属分类不能为空")
    private Long categoryId;

    @NotBlank(message = "风险名称不能为空")
    private String riskName;

    @NotBlank(message = "威胁类型不能为空")
    private String threatType;

    @NotBlank(message = "风险等级不能为空")
    @Pattern(regexp = "LOW|MEDIUM|HIGH|CRITICAL", message = "风险等级必须为 LOW / MEDIUM / HIGH / CRITICAL")
    private String riskLevel;

    @NotBlank(message = "潜在危害描述不能为空")
    private String harmDesc;

    @NotBlank(message = "防护建议不能为空")
    private String mitigationDesc;
}
