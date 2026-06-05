package com.todo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.oss")
public class OssConfig {

    private String accessKey = "";
    private String secretKey = "";
    private String bucket = "";
    private String domain = "";
    private String prefix = "todo/uploads";
    private long presignExpireSeconds = 3600;

    public String getAccessKey() { return accessKey; }
    public void setAccessKey(String accessKey) { this.accessKey = accessKey; }
    public String getSecretKey() { return secretKey; }
    public void setSecretKey(String secretKey) { this.secretKey = secretKey; }
    public String getBucket() { return bucket; }
    public void setBucket(String bucket) { this.bucket = bucket; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public String getPrefix() { return prefix; }
    public void setPrefix(String prefix) { this.prefix = prefix; }
    public long getPresignExpireSeconds() { return presignExpireSeconds; }
    public void setPresignExpireSeconds(long presignExpireSeconds) { this.presignExpireSeconds = presignExpireSeconds; }
}
