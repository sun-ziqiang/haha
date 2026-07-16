package com.linxian.common;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录态拦截器：校验 /api/** 下的鉴权接口是否携带合法 JWT，
 * 并把 userId 写入 request 属性供 Controller 使用。
 * 登录/注册/Demo/文档等白名单路径直接放行。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        // 白名单：认证接口、Demo、文档、健康检查
        if (path.startsWith("/api/c/auth")
                || path.equals("/api/c/demo")
                || path.equals("/api/b/demo")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3")
                || path.startsWith("/actuator")) {
            return true;
        }
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        String token = auth.substring(7);
        try {
            Long uid = jwtUtil.getUserId(token);
            request.setAttribute("userId", uid);
            return true;
        } catch (Exception e) {
            throw new BizException(ResultCode.TOKEN_EXPIRED);
        }
    }
}
