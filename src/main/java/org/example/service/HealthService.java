package org.example.service;

import org.example.dto.connection.DatabaseHealthDTO;
import org.example.dto.connection.HealthStatusDTO;
import org.example.dto.health.ExternalServiceHealthDTO;
import org.example.dto.health.SystemMetricsDTO;
import org.example.dto.health.VersionInfoDTO;

import java.util.List;

public interface HealthService {

    /**
     * 获取健康状态
     */
    HealthStatusDTO getHealthStatus();

    /**
     * 检查数据库健康状态
     */
    DatabaseHealthDTO checkDatabaseHealth();

    /**
     * 检查外部服务健康状态
     */
    List<ExternalServiceHealthDTO> checkExternalServices();

    /**
     * 获取系统指标
     */
    SystemMetricsDTO getSystemMetrics();

    /**
     * 获取版本信息
     */
    VersionInfoDTO getVersionInfo();
}
