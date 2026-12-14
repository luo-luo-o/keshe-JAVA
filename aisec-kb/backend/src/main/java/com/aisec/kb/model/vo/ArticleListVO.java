package com.aisec.kb.model.vo;

import com.aisec.kb.model.entity.KbTag;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章列表项视图对象（注意：列表不返回大字段 content，提升查询性能）
 */
@Data
public class ArticleListVO {

    private Long id;
    private String title;
    private Long categoryId;
    private String categoryName;
    private String summary;
    private Long authorId;
    private String authorName;
    private Long viewCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<KbTag> tags;
}
