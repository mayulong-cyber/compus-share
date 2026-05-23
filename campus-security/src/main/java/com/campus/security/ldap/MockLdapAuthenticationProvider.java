package com.campus.security.ldap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 模拟 LDAP 认证提供者，对接 MockLdapUserStore 完成用户验证
 */
@Component
public class MockLdapAuthenticationProvider implements AuthenticationProvider {

    private static final Logger log = LoggerFactory.getLogger(MockLdapAuthenticationProvider.class);

    private final MockLdapUserStore ldap用户存储;
    private final PasswordEncoder 密码编码器;

    public MockLdapAuthenticationProvider(MockLdapUserStore ldap用户存储, PasswordEncoder 密码编码器) {
        this.ldap用户存储 = ldap用户存储;
        this.密码编码器 = 密码编码器;
    }

    @Override
    public Authentication authenticate(Authentication 认证请求) throws AuthenticationException {
        String 账号 = 认证请求.getName();
        String 密码 = 认证请求.getCredentials().toString();

        log.info("模拟 LDAP 认证：账号 = {}", 账号);

        MockLdapUserStore.LdapUserEntry 用户条目 = ldap用户存储.查找用户(账号)
                .orElseThrow(() -> new BadCredentialsException("账号或密码错误"));

        if (!密码编码器.matches(密码, 用户条目.get加密密码())) {
            throw new BadCredentialsException("账号或密码错误");
        }

        log.info("用户 [{}] 认证成功，角色：{}", 用户条目.get姓名(), 用户条目.get角色());

        return new UsernamePasswordAuthenticationToken(
                账号,
                null,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + 用户条目.get角色()))
        );
    }

    @Override
    public boolean supports(Class<?> 认证类型) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(认证类型);
    }
}
