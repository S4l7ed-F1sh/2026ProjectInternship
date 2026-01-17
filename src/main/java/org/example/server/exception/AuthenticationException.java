package org.example.server.exception;

/**
 * 认证授权相关异常
 */
public class AuthenticationException extends BaseException {
    public AuthenticationException(String code, String message) {
        super(code, message, 401);
    }

    // 常用静态工厂方法
    public static AuthenticationException unauthorized() {
        return new AuthenticationException("UNAUTHORIZED", "Unauthorized Assessment");
    }

    public static AuthenticationException tokenExpired() {
        return new AuthenticationException("TOKEN_EXPIRED", "Assessment Expired");
    }

    public static AuthenticationException invalidToken() {
        return new AuthenticationException("INVALID_TOKEN", "Invalid Token");
    }

    public static AuthenticationException permissionDenied(String permission) {
        AuthenticationException ex = new AuthenticationException("PERMISSION_DENIED",
                String.format("Permission Denied: %s", permission));
        ex.addDetail("requiredPermission", permission);
        return ex;
    }
}
