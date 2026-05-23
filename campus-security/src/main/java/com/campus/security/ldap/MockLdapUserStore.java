package com.campus.security.ldap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 模拟 LDAP 用户存储
 * 启动时预置一批校内用户（学号/工号 + 密码），仿真 LDAP 目录服务
 */
@Component
public class MockLdapUserStore {

    private static final Logger log = LoggerFactory.getLogger(MockLdapUserStore.class);

    private final PasswordEncoder 密码编码器;
    private final Map<String, LdapUserEntry> 用户目录 = new ConcurrentHashMap<>();

    public MockLdapUserStore(PasswordEncoder 密码编码器) {
        this.密码编码器 = 密码编码器;
    }

    /**
     * 启动时初始化模拟 LDAP 用户数据
     * 学号 2023001 ~ 2023020 为学生，工号 T001 ~ T005 为教师，admin 为管理员
     */
    @PostConstruct
    public void 初始化模拟用户() {
        // 创建 20 名学生
        for (int i = 1; i <= 20; i++) {
            String 学号 = String.format("2023%03d", i);
            用户目录.put(学号, new LdapUserEntry(
                    学号,
                    密码编码器.encode("123456"),
                    "同学" + i,
                    "学生"
            ));
        }
        // 创建 5 名教师
        for (int i = 1; i <= 5; i++) {
            String 工号 = String.format("T%03d", i);
            用户目录.put(工号, new LdapUserEntry(
                    工号,
                    密码编码器.encode("123456"),
                    "教师" + i,
                    "教师"
            ));
        }
        // 创建管理员
        用户目录.put("admin", new LdapUserEntry(
                "admin",
                密码编码器.encode("123456"),
                "系统管理员",
                "管理员"
        ));
        log.info("模拟 LDAP 初始化完成，共加载 {} 个用户", 用户目录.size());
    }

    /**
     * 按学号/工号查找用户
     */
    public Optional<LdapUserEntry> 查找用户(String 学号或工号) {
        return Optional.ofNullable(用户目录.get(学号或工号));
    }

    /**
     * 新增用户到模拟 LDAP 目录
     */
    public void 添加用户(String 学号或工号, String 加密密码, String 姓名, String 角色) {
        用户目录.put(学号或工号, new LdapUserEntry(学号或工号, 加密密码, 姓名, 角色));
    }

    /**
     * 模拟 LDAP 中的用户条目
     */
    public static class LdapUserEntry {
        private final String 账号;
        private final String 加密密码;
        private final String 姓名;
        private final String 角色;

        public LdapUserEntry(String 账号, String 加密密码, String 姓名, String 角色) {
            this.账号 = 账号;
            this.加密密码 = 加密密码;
            this.姓名 = 姓名;
            this.角色 = 角色;
        }

        public String get账号() { return 账号; }
        public String get加密密码() { return 加密密码; }
        public String get姓名() { return 姓名; }
        public String get角色() { return 角色; }
    }
}
