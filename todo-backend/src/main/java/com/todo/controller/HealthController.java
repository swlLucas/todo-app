package com.todo.controller;

import com.todo.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    private final ObjectProvider<BuildProperties> buildPropertiesProvider;

    public HealthController(ObjectProvider<BuildProperties> buildPropertiesProvider) {
        this.buildPropertiesProvider = buildPropertiesProvider;
    }

    /**
     * 健康检查。BuildProperties 仅在 spring-boot-maven-plugin 执行 build-info
     * 后存在；本地 mvn test 阶段也会生成，所以测试环境也可读到版本号。
     */
    @Hidden
    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        BuildProperties bp = buildPropertiesProvider.getIfAvailable();
        return ApiResponse.success(Map.of(
                "status", "UP",
                "timestamp", System.currentTimeMillis(),
                "version", bp != null ? bp.getVersion() : "dev",
                "commit", getBuildValue(bp, "commit"),
                "tag", getBuildValue(bp, "tag"),
                "buildTime", bp != null && bp.getTime() != null ? bp.getTime().toString() : "dev"
        ));
    }

    private String getBuildValue(BuildProperties buildProperties, String key) {
        if (buildProperties == null) {
            return "dev";
        }
        String value = buildProperties.get(key);
        return value == null || value.isBlank() ? "dev" : value;
    }
}
