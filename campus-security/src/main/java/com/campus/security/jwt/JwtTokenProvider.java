package com.campus.security.jwt;

import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 令牌工具：签发、解析、校验
 */
@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String 密钥;

    @Value("${jwt.access-token-expire}")
    private long 访问令牌有效期;

    @Value("${jwt.refresh-token-expire}")
    private long 刷新令牌有效期;

    /**
     * 签发访问令牌（30 分钟有效）
     */
    public String 签发访问令牌(String 用户ID, String 角色) {
        return 签发令牌(用户ID, 角色, 访问令牌有效期);
    }

    /**
     * 签发刷新令牌（7 天有效）
     */
    public String 签发刷新令牌(String 用户ID, String 角色) {
        return 签发令牌(用户ID, 角色, 刷新令牌有效期);
    }

    private String 签发令牌(String 用户ID, String 角色, long 有效期) {
        Map<String, Object> 声明 = new HashMap<>();
        声明.put("userId", 用户ID);
        声明.put("role", 角色);
        Date 现在 = new Date();
        Date 过期时间 = new Date(现在.getTime() + 有效期);
        return Jwts.builder()
                .setClaims(声明)
                .setSubject(用户ID)
                .setIssuedAt(现在)
                .setExpiration(过期时间)
                .signWith(SignatureAlgorithm.HS512, 密钥)
                .compact();
    }

    /**
     * 从令牌中解析用户 ID
     */
    public String 解析用户ID(String 令牌) {
        return 获取声明(令牌).getSubject();
    }

    /**
     * 从令牌中解析角色
     */
    public String 解析角色(String 令牌) {
        return 获取声明(令牌).get("role", String.class);
    }

    /**
     * 校验令牌是否有效
     */
    public boolean 令牌是否有效(String 令牌) {
        try {
            获取声明(令牌);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * 获取令牌剩余有效时间（毫秒）
     */
    public long 获取剩余有效期(String 令牌) {
        Claims 声明 = 获取声明(令牌);
        return 声明.getExpiration().getTime() - System.currentTimeMillis();
    }

    private Claims 获取声明(String 令牌) {
        return Jwts.parser()
                .setSigningKey(密钥)
                .parseClaimsJws(令牌)
                .getBody();
    }
}
