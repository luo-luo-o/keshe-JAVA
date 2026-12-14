package com.aisec.kb.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 后台审核评论请求参数
 */
@Data
public class CommentAuditRequest {

    /** 审核结果：1-通过，2-驳回 */
    @NotNull(message = "审核状态不能为空")
    @Min(value = 1, message = "审核状态只能为 1(通过) 或 2(驳回)")
    @Max(value = 2, message = "审核状态只能为 1(通过) 或 2(驳回)")
    private Integer auditStatus;

    @Size(max = 200, message = "审核备注不能超过 200 字")
    private String auditRemark;
}
