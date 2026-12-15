package com.aisec.kb.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 安全文档与附件实体（对应 kb_attachment）
 */
@Data
@TableName("kb_attachment")
public class KbAttachment {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long articleId;
    private String originalName;
    private String storedName;
    private String filePath;
    private Long fileSize;
    private String fileExt;
    /** 文档类型：SECURITY_REPORT / STANDARD_DOC */
    private String docType;
    private Long downloadCount;
    private Long uploaderId;
    private LocalDateTime createTime;
}
