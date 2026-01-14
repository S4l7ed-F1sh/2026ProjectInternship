package org.example.controller;

import org.example.dto.common.ApiResponse;
import org.example.dto.connection.DatabaseHealthDTO;
import org.example.dto.connection.HealthStatusDTO;
import org.example.dto.health.ExternalServiceHealthDTO;
import org.example.dto.health.SystemMetricsDTO;
import org.example.dto.health.VersionInfoDTO;
import org.example.service.HealthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private final HealthService healthService;

    @Autowired
    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    /**
     * 应用健康检查
     */
    @GetMapping
    public ApiResponse<HealthStatusDTO> healthCheck() {
        HealthStatusDTO status = healthService.getHealthStatus();
        return ApiResponse.success(status);
    }

    /**
     * 数据库健康检查
     */
    @GetMapping("/database")
    public ApiResponse<DatabaseHealthDTO> databaseHealth() {
        DatabaseHealthDTO health = healthService.checkDatabaseHealth();
        return ApiResponse.success(health);
    }

    /**
     * 外部服务健康检查
     */
    @GetMapping("/external-services")
    public ApiResponse<List<ExternalServiceHealthDTO>> externalServicesHealth() {
        List<ExternalServiceHealthDTO> services = healthService.checkExternalServices();
        return ApiResponse.success(services);
    }

    /**
     * 系统指标
     */
    @GetMapping("/metrics")
    public ApiResponse<SystemMetricsDTO> systemMetrics() {
        SystemMetricsDTO metrics = healthService.getSystemMetrics();
        return ApiResponse.success(metrics);
    }

    /**
     * 服务版本信息
     */
    @GetMapping("/version")
    public ApiResponse<VersionInfoDTO> versionInfo() {
        VersionInfoDTO version = healthService.getVersionInfo();
        return ApiResponse.success(version);
    }
}
