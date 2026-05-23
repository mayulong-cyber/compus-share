package com.campus.admin.service;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.resource.entity.Resource;
import com.campus.resource.repository.ResourceRepository;
import com.campus.user.entity.User;
import com.campus.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminService.class);

    private final EntityManager 实体管理器;
    private final UserRepository 用户仓储;
    private final ResourceRepository 资源仓储;

    public AdminService(EntityManager 实体管理器,
                        UserRepository 用户仓储,
                        ResourceRepository 资源仓储) {
        this.实体管理器 = 实体管理器;
        this.用户仓储 = 用户仓储;
        this.资源仓储 = 资源仓储;
    }

    // ========== 用户管理 ==========

    public Map<String, Object> 获取用户列表(int 页码, int 每页大小, String 关键词, String 角色, String 状态) {
        StringBuilder sql = new StringBuilder("FROM 用户表 WHERE 1=1");
        StringBuilder countSql = new StringBuilder("SELECT COUNT(*) FROM 用户表 WHERE 1=1");

        if (关键词 != null && !关键词.isBlank()) {
            String like = " AND (姓名 LIKE '%" + 关键词 + "%' OR 学号或工号 LIKE '%" + 关键词 + "%')";
            sql.append(like);
            countSql.append(like);
        }
        if (角色 != null && !角色.isBlank()) {
            sql.append(" AND 角色 = '").append(角色).append("'");
            countSql.append(" AND 角色 = '").append(角色).append("'");
        }
        if (状态 != null && !状态.isBlank()) {
            sql.append(" AND 状态 = '").append(状态).append("'");
            countSql.append(" AND 状态 = '").append(状态).append("'");
        }

        sql.append(" ORDER BY 创建时间 DESC");

        BigInteger total = (BigInteger) 实体管理器.createNativeQuery(countSql.toString()).getSingleResult();
        List<User> users = 实体管理器.createNativeQuery(sql.toString(), User.class)
                .setFirstResult((页码 - 1) * 每页大小)
                .setMaxResults(每页大小)
                .getResultList();

        List<Map<String, Object>> 列表 = users.stream()
                .map(u -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("用户ID", u.getId());
                    m.put("学号或工号", u.get学号或工号());
                    m.put("姓名", u.get姓名());
                    m.put("角色", u.get角色().get角色名称());
                    m.put("积分", u.get积分());
                    m.put("等级", u.get等级());
                    m.put("状态", u.get状态());
                    m.put("创建时间", u.get创建时间());
                    return m;
                })
                .collect(Collectors.toList());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", total.longValue());
        结果.put("总页数", (int) Math.ceil((double) total.longValue() / 每页大小));
        结果.put("当前页", 页码);
        结果.put("列表", 列表);
        return 结果;
    }

    @Transactional
    public void 更新用户状态(Long 用户ID, String 状态) {
        User 用户 = 用户仓储.findById(用户ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));
        用户.set状态(状态);
        用户仓储.save(用户);
        log.info("用户状态已更新: id={}, 状态={}", 用户ID, 状态);
    }

    // ========== 资源审核 ==========

    public Map<String, Object> 获取审核资源列表(int 页码, int 每页大小) {
        PageRequest 分页请求 = PageRequest.of(页码 - 1, 每页大小, Sort.by(Sort.Direction.ASC, "创建时间"));
        Page<Resource> 分页结果 = 资源仓储.findBy状态("审核中", 分页请求);

        Map<Long, String> 用户姓名映射 = 获取用户姓名映射(分页结果.getContent());

        List<Map<String, Object>> 列表 = 分页结果.getContent().stream()
                .map(r -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("资源ID", r.getId());
                    m.put("标题", r.get标题());
                    m.put("分类ID", r.get分类ID());
                    m.put("文件大小", r.get文件大小());
                    m.put("上传者ID", r.get上传者ID());
                    m.put("上传者姓名", 用户姓名映射.getOrDefault(r.get上传者ID(), "未知"));
                    m.put("创建时间", r.get创建时间());
                    return m;
                })
                .collect(Collectors.toList());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 分页结果.getTotalElements());
        结果.put("总页数", 分页结果.getTotalPages());
        结果.put("当前页", 页码);
        结果.put("列表", 列表);
        return 结果;
    }

    @Transactional
    public void 审核资源(Long 资源ID, boolean 通过) {
        Resource 资源 = 资源仓储.findById(资源ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));
        资源.set状态(通过 ? "正常" : "下架");
        资源仓储.save(资源);
        log.info("资源审核完成: id={}, 状态={}", 资源ID, 资源.get状态());
    }

    // ========== 统计面板 ==========

    public Map<String, Object> 获取统计数据() {
        Map<String, Object> 统计 = new HashMap<>();

        // 用户总数
        BigInteger 用户总数 = (BigInteger) 实体管理器.createNativeQuery(
                "SELECT COUNT(*) FROM 用户表").getSingleResult();
        统计.put("用户总数", 用户总数.intValue());

        // 资源总数
        BigInteger 资源总数 = (BigInteger) 实体管理器.createNativeQuery(
                "SELECT COUNT(*) FROM 资源表 WHERE 状态 = '正常'").getSingleResult();
        统计.put("资源总数", 资源总数.intValue());

        // 今日新增用户
        BigInteger 今日新用户 = (BigInteger) 实体管理器.createNativeQuery(
                "SELECT COUNT(*) FROM 用户表 WHERE DATE(创建时间) = CURDATE()").getSingleResult();
        统计.put("今日新用户", 今日新用户.intValue());

        // 今日上传资源
        BigInteger 今日新资源 = (BigInteger) 实体管理器.createNativeQuery(
                "SELECT COUNT(*) FROM 资源表 WHERE DATE(创建时间) = CURDATE()").getSingleResult();
        统计.put("今日新资源", 今日新资源.intValue());

        // 评论总数
        BigInteger 评论总数 = (BigInteger) 实体管理器.createNativeQuery(
                "SELECT COUNT(*) FROM 评论表").getSingleResult();
        统计.put("评论总数", 评论总数.intValue());

        // 讨论帖总数
        BigInteger 帖子总数 = (BigInteger) 实体管理器.createNativeQuery(
                "SELECT COUNT(*) FROM 讨论帖表").getSingleResult();
        统计.put("帖子总数", 帖子总数.intValue());

        // 待审核资源数
        BigInteger 待审核数 = (BigInteger) 实体管理器.createNativeQuery(
                "SELECT COUNT(*) FROM 资源表 WHERE 状态 = '审核中'").getSingleResult();
        统计.put("待审核数", 待审核数.intValue());

        // 总下载量
        BigInteger 总下载量 = (BigInteger) 实体管理器.createNativeQuery(
                "SELECT COALESCE(SUM(下载数), 0) FROM 资源表").getSingleResult();
        统计.put("总下载量", 总下载量.intValue());

        return 统计;
    }

    private Map<Long, String> 获取用户姓名映射(List<Resource> 资源列表) {
        Set<Long> ids = 资源列表.stream().map(Resource::get上传者ID).collect(Collectors.toSet());
        if (ids.isEmpty()) return Map.of();
        return 用户仓储.findAllById(ids).stream()
                .collect(Collectors.toMap(User::getId, User::get姓名));
    }
}
