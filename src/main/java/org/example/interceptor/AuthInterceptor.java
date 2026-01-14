package org.example.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.example.exception.AuthenticationException;
import org.example.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
@Slf4j
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private AuthService authService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 如果是OPTIONS请求，直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头中获取token
        String token = extractToken(request);
        if (token == null) {
            throw AuthenticationException.unauthorized();
        }

        try {
            // 验证token
            String userId = authService.validateToken(token);

            // 将用户ID存入请求属性，供后续使用
            request.setAttribute("userId", userId);
            request.setAttribute("token", token);

            // 记录访问日志
            log.debug("用户访问: userId={}, path={}", userId, request.getRequestURI());

            return true;
        } catch (AuthenticationException e) {
            // 认证失败
            throw e;
        } catch (Exception e) {
            // 其他异常
            log.error("认证拦截器异常", e);
            throw AuthenticationException.unauthorized();
        }
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
