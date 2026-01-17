package org.example.server.exception;

/**
 * 资源操作异常（增删改查通用异常）
 */
public class ResourceException extends BaseException {
    public ResourceException(String code, String message) {
        super(code, message, 400);
    }

    // 常用静态工厂方法
    public static ResourceException alreadyExists(String resource, String id) {
        ResourceException ex = new ResourceException("RESOURCE_ALREADY_EXISTS",
                String.format("%s Resource Already Exists: %s", resource, id));
        ex.addDetail("resource", resource);
        ex.addDetail("id", id);
        return ex;
    }

    public static ResourceException notFound(String resource, String id) {
        ResourceException ex = new ResourceException("RESOURCE_NOT_FOUND",
                String.format("%s Resource Not Found: %s", resource, id));
        ex.addDetail("resource", resource);
        ex.addDetail("id", id);
        return ex;
    }

    public static ResourceException conflict(String resource, String operation) {
        ResourceException ex = new ResourceException("RESOURCE_CONFLICT",
                String.format("%s Resource Conflict: %s", resource, operation));
        ex.addDetail("resource", resource);
        ex.addDetail("operation", operation);
        return ex;
    }

    public static ResourceException invalidState(String resource, String state) {
        ResourceException ex = new ResourceException("RESOURCE_INVALID_STATE",
                String.format("%s Resource Invalid State: %s", resource, state));
        ex.addDetail("resource", resource);
        ex.addDetail("state", state);
        return ex;
    }
}
