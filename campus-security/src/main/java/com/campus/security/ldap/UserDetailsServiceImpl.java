package com.campus.security.ldap;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * UserDetailsService 实现，从模拟 LDAP 加载用户详情
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final MockLdapUserStore ldap用户存储;

    public UserDetailsServiceImpl(MockLdapUserStore ldap用户存储) {
        this.ldap用户存储 = ldap用户存储;
    }

    @Override
    public UserDetails loadUserByUsername(String 账号) throws UsernameNotFoundException {
        MockLdapUserStore.LdapUserEntry 用户条目 = ldap用户存储.查找用户(账号)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在：" + 账号));

        return new User(
                用户条目.get账号(),
                用户条目.get加密密码(),
                true, true, true, true,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + 用户条目.get角色()))
        );
    }
}
