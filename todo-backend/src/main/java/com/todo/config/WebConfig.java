package com.todo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 图片已迁移至七牛云 OSS，本地静态资源映射不再需要。
 * 保留此类以便后续扩展其他 MVC 配置。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
}
