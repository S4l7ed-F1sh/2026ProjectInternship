package org.example.dto.health;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter @Setter
public class VersionInfoDTO {
    private String applicationName;
    private String version;
    private String buildTimestamp;
    private String javaVersion;
    private String springVersion;
    private Map<String, String> dependencies;
}
