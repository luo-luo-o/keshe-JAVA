package com.aisec.kb.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 前台发表评论请求参数
 */
@Data
public class CommentCreateRequest {

    @NotNull(message = "文章ID不能为空")
    private Long articleId;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 800, message = "评论内容不能超过 800 字")
    private String content;
}
