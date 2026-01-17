package org.example.server.exception;

/**
 * 系统内部异常
 */
public class SystemException extends BaseException {
    public SystemException(String code, String message) {
        super(code, message, 500);
    }

    public SystemException(String code, String message, Throwable cause) {
        super(code, message, 500, cause);
    }

    // 常用静态工厂方法
    public static SystemException internalError(String message) {
        return new SystemException("INTERNAL_ERROR", message);
    }

    public static SystemException serviceUnavailable(String service) {
        return new SystemException("SERVICE_UNAVAILABLE",
                String.format("Service Unavailable: %s", service));
    }

    public static SystemException databaseError(String operation, Throwable cause) {
        SystemException ex = new SystemException("DATABASE_ERROR",
                String.format("Database Error: %s", operation), cause);
        ex.addDetail("operation", operation);
        return ex;
    }

    public static SystemException externalServiceError(String service, Throwable cause) {
        SystemException ex = new SystemException("EXTERNAL_SERVICE_ERROR",
                String.format("External Service Error: %s", service), cause);
        ex.addDetail("service", service);
        return ex;
    }
}
