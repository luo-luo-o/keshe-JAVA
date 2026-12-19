package com.aisec.kb.security;

import com.aisec.kb.common.ErrorCode;
import com.aisec.kb.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 统一认证与鉴权拦截器
 * 1. 解析 Authorization: Bearer <token> 并写入 UserContext
 * 2. 对需要登录或标记了 @RequireAdmin 的接口执行权限校验
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 1. 尝试解析请求头中的 JWT
        String authHeader = request.getHeader("Authorization");
        LoginUser loginUser = null;
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            loginUser = jwtUtil.parseToken(token);
            if (loginUser != null) {
                UserContext.set(loginUser);
            }
        }

        String uri = request.getRequestURI();
        String method = request.getMethod();

        // 2. 判断当前接口是否需要管理员权限
        boolean requireAdmin = uri.startsWith("/api/v1/admin");
        if (!requireAdmin && handler instanceof HandlerMethod hm) {
            requireAdmin = hm.hasMethodAnnotation(RequireAdmin.class)
                    || hm.getBeanType().isAnnotationPresent(RequireAdmin.class);
        }

        if (requireAdmin) {
            if (loginUser == null) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED);
            }
            if (!loginUser.isAdmin()) {
                throw new BusinessException(ErrorCode.FORBIDDEN, "仅管理员可执行该操作");
            }
            return true;
        }

        // 3. 判断当前接口是否需要普通登录态
        boolean requireLogin = uri.startsWith("/api/v1/me/") || uri.equals("/api/v1/auth/me")
                || uri.equals("/api/v1/comments/mine")
                || (uri.equals("/api/v1/comments") && "POST".equalsIgnoreCase(method));

        if (requireLogin && loginUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 务必清理 ThreadLocal，防止线程池复用导致用户信息串号
        UserContext.clear();
    }
}
