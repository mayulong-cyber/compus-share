package com.campus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 校内资源分享平台 — 启动入口
 */
@SpringBootApplication(scanBasePackages = "com.campus")
@EntityScan(basePackages = "com.campus")
@EnableJpaRepositories(basePackages = "com.campus")
public class CampusApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusApplication.class, args);
    }
}
