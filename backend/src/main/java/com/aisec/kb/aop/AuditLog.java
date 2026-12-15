package com.aisec.kb.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 后台操作审计日志注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditLog {

    /** 业务模块名称，例如：文章管理、风险管理 */
    String module();

    /** 操作动作名称，例如：新增、修改、删除、审核 */
    String action();
}
