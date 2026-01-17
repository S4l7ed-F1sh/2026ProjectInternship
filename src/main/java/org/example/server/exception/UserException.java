package org.example.server.exception;

/**
 * 用户相关异常
 */
public class UserException extends BaseException {
    public UserException(String code, String message) {
        super(code, message, 400);
    }

    // 常用静态工厂方法
    public static UserException notFound(String userId) {
        UserException ex = new UserException("USER_NOT_FOUND",
                String.format("Unknown user: %s", userId));
        ex.addDetail("userId", userId);
        return ex;
    }

    public static UserException alreadyExists(String identifier) {
        return new UserException("USER_ALREADY_EXISTS",
                String.format("User already exists: %s", identifier));
    }

    public static UserException invalidCredentials() {
        return new UserException("INVALID_CREDENTIALS", "Wrong username or password");
    }

    public static UserException statusConflict(String status) {
        return new UserException("USER_STATUS_CONFLICT",
                String.format("Conflict user status: %s", status));
    }
}
