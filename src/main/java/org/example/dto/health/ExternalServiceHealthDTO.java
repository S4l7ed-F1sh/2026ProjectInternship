package org.example.dto.health;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ExternalServiceHealthDTO {
    private String serviceName;
    private String status;
    private String endpoint;
    private long responseTime;
    private String error;
}
