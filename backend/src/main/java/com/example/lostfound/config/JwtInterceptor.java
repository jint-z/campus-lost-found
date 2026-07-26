package com.example.lostfound.config;

import com.example.lostfound.utils.JwtUtils;
import com.example.lostfound.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 拦截器 —— 从请求头解析 Token 并存入 UserContext
 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // 不放行，由 controller 自行判断是否需要登录
            // 这里返回 true，具体校验在 controller 或 service 中通过 @NeedLogin 或手动判断
            return true;
        }

        String token = authHeader.substring(7);
        try {
            if (JwtUtils.isExpired(token)) {
                response.setStatus(401);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"Token已过期，请重新登录\",\"data\":null}");
                return false;
            }
            Long userId = JwtUtils.getUserId(token);
            UserContext.setUserId(userId);
            return true;
        } catch (Exception e) {
            log.warn("Token 解析失败: {}", e.getMessage());
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            try {
                response.getWriter().write("{\"code\":401,\"message\":\"Token无效，请重新登录\",\"data\":null}");
            } catch (Exception ignored) {}
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 请求结束后清除 ThreadLocal，防止内存泄漏
        UserContext.clear();
    }
}
