package com.aisec.kb.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文章-标签关联实体（对应 kb_article_tag）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("kb_article_tag")
public class KbArticleTag {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long articleId;
    private Long tagId;
}
