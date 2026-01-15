package org.example.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource("classpath:server.properties")
public class ServerConfig {

    @Value("${server.ip}")
    private String serverIp;

    @Value("${server.port}")
    private int serverPort;

    @Value("${server.wsUrl}")
    private String wsUrl;

    @Value("${server.apiUrl}")
    private String apiUrl;

    public String getServerIp() {
        return serverIp;
    }

    public int getServerPort() {
        return serverPort;
    }

    public String getWsUrl() {
        return wsUrl;
    }

    public String getApiUrl() {
        return apiUrl;
    }
}
