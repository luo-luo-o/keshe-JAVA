package com.aisec.kb.aop;

import com.aisec.kb.mapper.SysAuditLogMapper;
import com.aisec.kb.model.entity.SysAuditLog;
import com.aisec.kb.security.LoginUser;
import com.aisec.kb.security.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 后台操作审计日志切面
 * 自动拦截标注了 @AuditLog 的控制器方法，记录操作人、模块、动作、IP、耗时与执行结果
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final SysAuditLogMapper auditLogMapper;

    @Around("@annotation(auditLog)")
    public Object recordAuditLog(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        long start = System.currentTimeMillis();
        SysAuditLog record = new SysAuditLog();
        record.setModule(auditLog.module());
        record.setAction(auditLog.action());
        record.setCreateTime(LocalDateTime.now());

        // 获取操作人信息
        LoginUser user = UserContext.get();
        if (user != null) {
            record.setOperatorId(user.getUserId());
            record.setOperatorName(user.getUsername());
        }

        // 获取 HTTP 请求上下文
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            record.setRequestUri(request.getRequestURI());
            record.setRequestMethod(request.getMethod());
            record.setIp(extractClientIp(request));
        } else {
            record.setRequestUri("");
            record.setRequestMethod("");
        }

        // 尝试从第一个简单类型参数提取 targetId（例如删除/修改接口的 @PathVariable Long id）
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0 && (args[0] instanceof Long || args[0] instanceof Integer || args[0] instanceof String)) {
            record.setTargetId(String.valueOf(args[0]));
        }

        try {
            Object result = joinPoint.proceed();
            record.setStatus(1);
            return result;
        } catch (Throwable ex) {
            record.setStatus(0);
            String msg = ex.getMessage();
            record.setErrorMsg(msg != null && msg.length() > 480 ? msg.substring(0, 480) : msg);
            throw ex;
        } finally {
            record.setCostMs(System.currentTimeMillis() - start);
            try {
                auditLogMapper.insert(record);
            } catch (Exception e) {
                log.error("写入审计日志失败: {}", e.getMessage());
            }
        }
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
