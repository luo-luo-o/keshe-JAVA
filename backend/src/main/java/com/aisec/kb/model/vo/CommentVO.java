package com.aisec.kb.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评论视图对象（附带文章标题与评论人昵称）
 */
@Data
public class CommentVO {

    private Long id;
    private Long articleId;
    private String articleTitle;
    private Long userId;
    private String userNickname;
    private String content;
    private Integer auditStatus;
    private String auditRemark;
    private LocalDateTime auditTime;
    private LocalDateTime createTime;
}
