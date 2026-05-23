package com.campus.security.filter;

import com.campus.security.jwt.JwtTokenProvider;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

/**
 * JWT 认证过滤器：从请求头提取 Bearer 令牌并验证
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final RedisTemplate<String, String> redisTemplate;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider,
                                   RedisTemplate<String, String> redisTemplate) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.redisTemplate = redisTemplate;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest 请求, HttpServletResponse 响应,
                                    FilterChain 过滤器链) throws ServletException, IOException {
        String 令牌 = 从请求提取令牌(请求);
        if (StringUtils.hasText(令牌) && jwtTokenProvider.令牌是否有效(令牌)) {
            // 检查令牌是否在黑名单中（已退出登录）
            String 是否黑名单 = redisTemplate.opsForValue().get("黑名单令牌:" + 令牌);
            if ("1".equals(是否黑名单)) {
                过滤器链.doFilter(请求, 响应);
                return;
            }

            String 用户ID = jwtTokenProvider.解析用户ID(令牌);
            String 角色 = jwtTokenProvider.解析角色(令牌);
            String 权限 = "ROLE_" + 角色;

            UsernamePasswordAuthenticationToken 认证 =
                    new UsernamePasswordAuthenticationToken(用户ID, null,
                            Collections.singletonList(new SimpleGrantedAuthority(权限)));
            SecurityContextHolder.getContext().setAuthentication(认证);

            // 将用户信息注入 request，方便 Controller 直接获取
            请求.setAttribute("userId", 用户ID);
            请求.setAttribute("userRole", 角色);
        }
        过滤器链.doFilter(请求, 响应);
    }

    private String 从请求提取令牌(HttpServletRequest 请求) {
        String 认证头 = 请求.getHeader("Authorization");
        if (StringUtils.hasText(认证头) && 认证头.startsWith("Bearer ")) {
            return 认证头.substring(7);
        }
        return null;
    }
}
