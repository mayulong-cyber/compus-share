package com.campus.resource.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadConfig {
    private String path = "./uploads";
    private String maxSize = "50MB";

    public String get路径() { return path; }
    public void setPath(String path) { this.path = path; }
    public String get最大大小() { return maxSize; }
    public void setMaxSize(String maxSize) { this.maxSize = maxSize; }
}
