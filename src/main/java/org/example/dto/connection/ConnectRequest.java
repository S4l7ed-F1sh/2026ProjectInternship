package org.example.dto.connection;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.Map;

@Getter @Setter
public class ConnectRequest {
    @NotBlank
    private String sessionId;

    private Map<String, Object> deviceInfo;
    private String clientVersion;
    private String platform;
}
