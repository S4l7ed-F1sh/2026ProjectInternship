package org.example.dto.connection;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter @Setter
public class DatabaseHealthDTO {
    private String status;
    private String connectionUrl;
    private long responseTime;
    private Map<String, Object> metrics;
}
