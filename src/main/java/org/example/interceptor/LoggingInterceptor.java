package org.example.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.UUID;

@Component
@Slf4j
public class LoggingInterceptor implements HandlerInterceptor {

    private static final ThreadLocal<Long> startTime = new ThreadLocal<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 生成请求ID
        String requestId = UUID.randomUUID().toString();
        request.setAttribute("requestId", requestId);

        // 记录请求开始时间
        startTime.set(System.currentTimeMillis());

        // 记录请求信息
        if (log.isDebugEnabled()) {
            log.debug("请求开始: requestId={}, method={}, path={}, params={}",
                    requestId, request.getMethod(), request.getRequestURI(),
                    request.getParameterMap());
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Long start = startTime.get();
        if (start != null) {
            long duration = System.currentTimeMillis() - start;
            String requestId = (String) request.getAttribute("requestId");

            if (ex != null) {
                log.error("请求异常: requestId={}, duration={}ms, status={}, exception={}",
                        requestId, duration, response.getStatus(), ex.getMessage(), ex);
            } else if (log.isDebugEnabled()) {
                log.debug("请求完成: requestId={}, duration={}ms, status={}",
                        requestId, duration, response.getStatus());
            }

            // 清理ThreadLocal
            startTime.remove();
        }
    }
}
