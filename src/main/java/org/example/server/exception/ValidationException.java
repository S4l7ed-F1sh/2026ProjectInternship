package org.example.server.exception;

import lombok.Getter;
import org.springframework.validation.BindingResult;

import java.util.ArrayList;
import java.util.List;

/**
 * 参数验证异常
 */
@Getter
public class ValidationException extends BaseException {
    private final List<FieldError> fieldErrors;

    public ValidationException(String code, String message) {
        super(code, message, 400);
        this.fieldErrors = new ArrayList<>();
    }

    public ValidationException(String code, String message, List<FieldError> fieldErrors) {
        super(code, message, 400);
        this.fieldErrors = fieldErrors != null ? fieldErrors : new ArrayList<>();
        this.addDetail("fieldErrors", this.fieldErrors);
    }

    public void addFieldError(String field, String message) {
        fieldErrors.add(new FieldError(field, message));
    }

    // 常用静态工厂方法
    public static ValidationException fromBindingResult(BindingResult bindingResult) {
        ValidationException ex = new ValidationException("VALIDATION_FAILED", "Validation Failed");
        for (org.springframework.validation.FieldError error : bindingResult.getFieldErrors()) {
            ex.addFieldError(error.getField(), error.getDefaultMessage());
        }
        return ex;
    }

    public static ValidationException invalidParameter(String parameter, String reason) {
        ValidationException ex = new ValidationException("INVALID_PARAMETER",
                String.format("Invalid Parameter: %s", parameter));
        ex.addFieldError(parameter, reason);
        return ex;
    }

    // 字段错误内部类
    @Getter
    public static class FieldError {
        private final String field;
        private final String message;

        public FieldError(String field, String message) {
            this.field = field;
            this.message = message;
        }
    }
}
