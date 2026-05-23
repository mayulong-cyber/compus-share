package com.campus.user.service;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.common.util.SnowflakeIdGenerator;
import com.campus.security.jwt.JwtTokenProvider;
import com.campus.security.ldap.MockLdapAuthenticationProvider;
import com.campus.security.ldap.MockLdapUserStore;
import com.campus.user.entity.RoleEnum;
import com.campus.user.entity.User;
import com.campus.user.repository.PointsLogRepository;
import com.campus.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 用户业务服务
 */
@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final EntityManager 实体管理器;
    private final UserRepository 用户仓储;
    private final PointsLogRepository 积分日志仓储;
    private final JwtTokenProvider jwt令牌工具;
    private final PasswordEncoder 密码编码器;
    private final MockLdapAuthenticationProvider 模拟LDAP认证;
    private final MockLdapUserStore 模拟LDAP存储;
    private final RedisTemplate<String, String> redisTemplate;
    private final SnowflakeIdGenerator id生成器 = new SnowflakeIdGenerator(1);

    /** 等级积分阈值 */
    private static final int[] 等级阈值 = {0, 10, 50, 150, 500, 1500};

    public UserService(EntityManager 实体管理器,
                       UserRepository 用户仓储, PointsLogRepository 积分日志仓储,
                       JwtTokenProvider jwt令牌工具,
                       PasswordEncoder 密码编码器,
                       MockLdapAuthenticationProvider 模拟LDAP认证,
                       MockLdapUserStore 模拟LDAP存储,
                       RedisTemplate<String, String> redisTemplate) {
        this.实体管理器 = 实体管理器;
        this.用户仓储 = 用户仓储;
        this.积分日志仓储 = 积分日志仓储;
        this.jwt令牌工具 = jwt令牌工具;
        this.密码编码器 = 密码编码器;
        this.模拟LDAP认证 = 模拟LDAP认证;
        this.模拟LDAP存储 = 模拟LDAP存储;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 登录：走模拟 LDAP 认证，签发 JWT
     */
    public Map<String, Object> 登录(String 账号, String 密码) {
        Authentication 认证请求 = new UsernamePasswordAuthenticationToken(账号, 密码);
        模拟LDAP认证.authenticate(认证请求);

        User 用户 = 同步用户到数据库(账号);

        String 访问令牌 = jwt令牌工具.签发访问令牌(用户.getId().toString(), 用户.get角色().name());
        String 刷新令牌 = jwt令牌工具.签发刷新令牌(用户.getId().toString(), 用户.get角色().name());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("访问令牌", 访问令牌);
        结果.put("刷新令牌", 刷新令牌);
        结果.put("用户姓名", 用户.get姓名());
        结果.put("角色", 用户.get角色().get角色名称());
        结果.put("用户ID", 用户.getId().toString());
        return 结果;
    }

    /**
     * 获取当前登录用户的完整信息
     */
    public Map<String, Object> 获取个人信息(Long 用户ID) {
        User 用户 = 获取用户信息(用户ID);
        Map<String, Object> 用户统计数据 = 获取用户统计(用户ID);

        Map<String, Object> 信息 = new HashMap<>();
        信息.put("用户ID", 用户.getId());
        信息.put("学号或工号", 用户.get学号或工号());
        信息.put("姓名", 用户.get姓名());
        信息.put("角色", 用户.get角色().get角色名称());
        信息.put("积分", 用户.get积分());
        信息.put("等级", 计算等级(用户.get积分()));
        信息.put("下一级所需积分", 下一级所需积分(用户.get积分()));
        信息.put("等级进度百分比", 计算等级进度(用户.get积分()));
        信息.put("头像", 用户.get头像());
        信息.put("状态", 用户.get状态());
        信息.put("创建时间", 用户.get创建时间());
        信息.putAll(用户统计数据);
        return 信息;
    }

    /**
     * 获取用户主页信息（含统计数据）
     */
    public Map<String, Object> 获取用户主页(Long 用户ID) {
        Map<String, Object> 信息 = 获取个人信息(用户ID);
        // 主页不返回学号/工号（隐私保护）
        信息.remove("学号或工号");
        return 信息;
    }

    /**
     * 刷新访问令牌
     */
    public Map<String, Object> 刷新令牌(String 刷新令牌) {
        if (!jwt令牌工具.令牌是否有效(刷新令牌)) {
            throw new BusinessException(ResultCode.未授权);
        }
        String 用户ID = jwt令牌工具.解析用户ID(刷新令牌);
        String 角色 = jwt令牌工具.解析角色(刷新令牌);

        // 检查旧令牌是否已拉黑
        String 是否黑名单 = redisTemplate.opsForValue().get("黑名单令牌:" + 刷新令牌);
        if ("1".equals(是否黑名单)) {
            throw new BusinessException(ResultCode.未授权);
        }

        String 新访问令牌 = jwt令牌工具.签发访问令牌(用户ID, 角色);
        Map<String, Object> 结果 = new HashMap<>();
        结果.put("访问令牌", 新访问令牌);
        return 结果;
    }

    /**
     * 退出登录：将令牌加入 Redis 黑名单
     */
    public void 退出登录(String 令牌) {
        if (令牌 != null && jwt令牌工具.令牌是否有效(令牌)) {
            long 剩余有效期 = jwt令牌工具.获取剩余有效期(令牌);
            if (剩余有效期 > 0) {
                redisTemplate.opsForValue().set("黑名单令牌:" + 令牌, "1", 剩余有效期, TimeUnit.MILLISECONDS);
            }
        }
    }

    /**
     * 根据积分计算等级（1-6）
     */
    public int 计算等级(int 积分) {
        for (int i = 等级阈值.length - 1; i >= 0; i--) {
            if (积分 >= 等级阈值[i]) {
                return i + 1;
            }
        }
        return 1;
    }

    /**
     * 获取下一级所需积分
     */
    private int 下一级所需积分(int 积分) {
        int 当前等级 = 计算等级(积分);
        if (当前等级 >= 等级阈值.length) {
            return 等级阈值[等级阈值.length - 1]; // 满级
        }
        return 等级阈值[当前等级]; // 当前等级对应的阈值即为下一级门槛
    }

    /**
     * 计算等级进度百分比
     */
    private int 计算等级进度(int 积分) {
        int 当前等级 = 计算等级(积分);
        if (当前等级 >= 等级阈值.length) {
            return 100;
        }
        int 当前门槛 = 等级阈值[当前等级 - 1];
        int 下一级门槛 = 等级阈值[当前等级];
        return (int) (((double)(积分 - 当前门槛) / (下一级门槛 - 当前门槛)) * 100);
    }

    /**
     * 获取用户统计数据（上传数、下载数、收藏数、获赞数、关注数、粉丝数）
     */
    public Map<String, Object> 获取用户统计(Long 用户ID) {
        Map<String, Object> 统计 = new HashMap<>();
        统计.put("上传数", 积分日志仓储.countBy用户IDAnd原因(用户ID, "上传资源"));
        统计.put("下载数", 积分日志仓储.countBy用户IDAnd原因(用户ID, "资源被下载"));
        统计.put("关注数", 安全计数("SELECT COUNT(*) FROM 关注表 WHERE 关注者ID = ?", 用户ID));
        统计.put("粉丝数", 安全计数("SELECT COUNT(*) FROM 关注表 WHERE 被关注者ID = ?", 用户ID));
        统计.put("获赞数", 安全计数("SELECT COALESCE(SUM(`点赞数`), 0) FROM 评论表 WHERE 用户ID = ?", 用户ID));
        统计.put("收藏数", 安全计数("SELECT COUNT(*) FROM 收藏表 WHERE 用户ID = ?", 用户ID));
        return 统计;
    }

    private int 安全计数(String sql, Long 用户ID) {
        try {
            return ((BigInteger) 实体管理器.createNativeQuery(sql)
                    .setParameter(1, 用户ID).getSingleResult()).intValue();
        } catch (Exception e) {
            log.warn("统计查询失败（表可能尚不存在）: {}", e.getMessage());
            return 0;
        }
    }

    /**
     * 获取用户实体
     */
    public User 获取用户信息(Long 用户ID) {
        return 用户仓储.findById(用户ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));
    }

    /**
     * 首次登录时将 LDAP 用户同步到本地 MySQL
     */
    @Transactional
    public User 同步用户到数据库(String 账号) {
        Optional<User> 已有用户 = 用户仓储.findBy学号或工号(账号);
        if (已有用户.isPresent()) {
            return 已有用户.get();
        }
        MockLdapUserStore.LdapUserEntry ldap条目 = 模拟LDAP存储.查找用户(账号)
                .orElseThrow(() -> new BusinessException(ResultCode.账号或密码错误));

        User 新用户 = new User();
        新用户.setId(id生成器.生成ID());
        新用户.set学号或工号(ldap条目.get账号());
        新用户.set密码(ldap条目.get加密密码());
        新用户.set姓名(ldap条目.get姓名());
        新用户.set角色(RoleEnum.valueOf(ldap条目.get角色()));
        新用户.set积分(0);
        新用户.set等级(1);
        新用户.set头像(null);
        新用户.set状态("启用");

        用户仓储.save(新用户);
        log.info("新用户同步至数据库：{} ({})", 新用户.get姓名(), 新用户.get学号或工号());
        return 新用户;
    }
}
