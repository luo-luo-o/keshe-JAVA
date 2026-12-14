package com.aisec.kb.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台操作审计日志实体（对应 sys_audit_log）
 */
@Data
@TableName("sys_audit_log")
public class SysAuditLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long operatorId;
    private String operatorName;
    private String module;
    private String action;
    private String targetId;
    private String requestUri;
    private String requestMethod;
    private String ip;
    /** 状态：1-成功，0-失败 */
    private Integer status;
    private Long costMs;
    private String errorMsg;
    private LocalDateTime createTime;
}
