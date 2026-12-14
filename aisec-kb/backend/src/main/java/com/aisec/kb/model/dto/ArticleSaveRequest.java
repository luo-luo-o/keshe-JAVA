package com.aisec.kb.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 后台新增/编辑文章请求参数
 */
@Data
public class ArticleSaveRequest {

    @NotBlank(message = "文章标题不能为空")
    @Size(max = 200, message = "文章标题不能超过 200 个字符")
    private String title;

    @NotNull(message = "所属分类不能为空")
    private Long categoryId;

    @Size(max = 500, message = "文章摘要不能超过 500 个字符")
    private String summary;

    @NotBlank(message = "正文内容不能为空")
    private String content;

    /** 状态：1-已发布，0-草稿 */
    private Integer status = 1;

    /** 关联的标签ID列表 */
    private List<Long> tagIds;

    /** 关联的附件ID列表 */
    private List<Long> attachmentIds;
}
