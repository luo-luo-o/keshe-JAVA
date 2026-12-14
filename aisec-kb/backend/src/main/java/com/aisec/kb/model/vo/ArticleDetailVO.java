package com.aisec.kb.model.vo;

import com.aisec.kb.model.entity.KbAttachment;
import com.aisec.kb.model.entity.KbTag;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章详情视图对象（含正文、标签、关联风险卡片、关联附件）
 */
@Data
public class ArticleDetailVO {

    private Long id;
    private String title;
    private Long categoryId;
    private String categoryName;
    private String summary;
    private String content;
    private Long authorId;
    private String authorName;
    private Long viewCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<KbTag> tags;
    private List<RiskCardVO> riskCards;
    private List<KbAttachment> attachments;
}
