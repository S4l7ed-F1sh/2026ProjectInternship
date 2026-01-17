package org.example.server.dto.common;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;

@Getter @Setter
public class ApiResponse<T> {
    private boolean success;
    private String code;
    private String message;
    private T data;
    private long timestamp;
    private String requestId;

    public ApiResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    public ApiResponse(boolean success, String message, T data, String code, String requestId) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.code = code;
        this.timestamp = System.currentTimeMillis();
        this.requestId = requestId;
    }

    // 静态工厂方法 - 成功
    public static <T> ApiResponse<T> success(T data) {
        return success(data, "ApiResponse.success");
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setCode("SUCCESS");
        response.setMessage(message);
        response.setData(data);
        response.setTimestamp(System.currentTimeMillis());
        return response;
    }

    // 静态工厂方法 - 失败
    public static <T> ApiResponse<T> error(String code, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setCode(code);
        response.setMessage(message);
        response.setTimestamp(System.currentTimeMillis());
        return response;
    }

    // 显式添加 setData 方法以确保可用
    public ApiResponse<T> setData(T data) {
        this.data = data;
        return this;
    }

    public static <T> ApiResponse<T> error(String code, String message, T data) {
        ApiResponse<T> response = error(code, message);
        response.setData(data);
        return response;
    }

    // 分页
    public static <T> ApiResponse<PageResult<T>> page(Page<T> pageData) {
        PageResult<T> pageResult = new PageResult<>(
                pageData.getContent(),
                pageData.getNumber(),
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages()
        );
        return success(pageResult, "ApiResponse.pageSuccess");
    }

}
