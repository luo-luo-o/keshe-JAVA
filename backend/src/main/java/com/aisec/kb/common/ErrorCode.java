package com.aisec.kb.common;

import lombok.Getter;

/**
 * 统一业务错误码枚举
 */
@Getter
public enum ErrorCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(40000, "请求参数不合法"),
    UNAUTHORIZED(40100, "未登录或登录已过期，请重新登录"),
    FORBIDDEN(40300, "无权执行该操作"),
    NOT_FOUND(40400, "请求的资源不存在"),
    CONFLICT(40900, "数据已存在或状态冲突"),
    FILE_ERROR(42000, "文件上传或下载处理失败"),
    SYSTEM_ERROR(50000, "系统内部异常，请稍后重试");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
