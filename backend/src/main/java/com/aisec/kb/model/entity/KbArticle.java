package com.aisec.kb.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 安全知识文章实体（对应 kb_article）
 */
@Data
@TableName("kb_article")
public class KbArticle {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private Long categoryId;
    private String summary;
    private String content;
    private Long authorId;
    private Long viewCount;
    /** 状态：1-已发布，0-草稿，2-待审核，3-已驳回 */
    private Integer status;
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
