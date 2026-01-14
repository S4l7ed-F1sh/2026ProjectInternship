package org.example.dto.connection;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter @Setter
public class HealthStatusDTO {
    private String status;
    private String version;
    private LocalDateTime timestamp;
    private Map<String, String> details;

    public enum Status {
        UP, DOWN, DEGRADED
    }
}
