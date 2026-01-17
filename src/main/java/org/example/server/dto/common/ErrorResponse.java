package org.example.server.dto.common;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Getter @Setter
public class ErrorResponse {
    private String requestId;
    private String path;
    private String method;
    private int status;
    private String error;
    private String message;
    private LocalDateTime timestamp;
    private Map<String, Object> details;

    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public ErrorResponse(HttpServletRequest request, HttpStatus status, String error, String message) {
        this.requestId = (String) request.getAttribute("requestId");
        this.path = request.getRequestURI();
        this.method = request.getMethod();
        this.status = status.value();
        this.error = error;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public void addDetail(String key, Object value) {
        if (details == null) {
            details = new HashMap<>();
        }
        details.put(key, value);
    }
}
