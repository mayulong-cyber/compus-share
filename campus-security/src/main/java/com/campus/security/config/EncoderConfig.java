package com.campus.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码编码器独立配置，打破 SecurityConfig 的循环依赖
 */
@Configuration
public class EncoderConfig {

    @Bean
    public PasswordEncoder 密码编码器() {
        return new BCryptPasswordEncoder();
    }
}
