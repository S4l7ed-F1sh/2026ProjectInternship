package org.example.dto.health;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter @Setter
public class SystemMetricsDTO {
    private long totalMemory;
    private long freeMemory;
    private long maxMemory;
    private int availableProcessors;
    private double systemLoad;
    private long uptime;
    private Map<String, Long> threadInfo;
    private Map<String, Object> jvmInfo;
}
