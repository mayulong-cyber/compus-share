package com.campus.social.service;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.common.util.SnowflakeIdGenerator;
import com.campus.social.entity.DiscussionPost;
import com.campus.social.entity.DiscussionSection;
import com.campus.social.repository.DiscussionRepository;
import com.campus.user.entity.User;
import com.campus.user.repository.UserRepository;
import com.campus.user.service.PointsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DiscussionService {

    private static final Logger log = LoggerFactory.getLogger(DiscussionService.class);

    private final DiscussionRepository 讨论仓储;
    private final UserRepository 用户仓储;
    private final PointsService 积分服务;
    private final SnowflakeIdGenerator id生成器 = new SnowflakeIdGenerator(4);

    public DiscussionService(DiscussionRepository 讨论仓储, UserRepository 用户仓储, PointsService 积分服务) {
        this.讨论仓储 = 讨论仓储;
        this.用户仓储 = 用户仓储;
        this.积分服务 = 积分服务;
    }

    @Transactional
    public Map<String, Object> 发布帖子(Long 版块ID, Long 用户ID, String 标题, String 内容) {
        if (标题 == null || 标题.isBlank() || 内容 == null || 内容.isBlank()) {
            throw new BusinessException(ResultCode.内容不能为空);
        }
        // Verify section exists
        try {
            DiscussionSection.根据ID(版块ID.intValue());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ResultCode.参数错误);
        }

        DiscussionPost 帖子 = new DiscussionPost();
        帖子.setId(id生成器.生成ID());
        帖子.set版块ID(版块ID);
        帖子.set用户ID(用户ID);
        帖子.set标题(标题.trim());
        帖子.set内容(内容.trim());
        帖子 = 讨论仓储.save(帖子);

        积分服务.增加积分(用户ID, 3, "发布讨论帖");

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("帖子ID", 帖子.getId());
        结果.put("创建时间", 帖子.get创建时间());
        return 结果;
    }

    public Map<String, Object> 获取帖子列表(Long 版块ID, int 页码, int 每页大小, String 关键词) {
        Sort 排序 = Sort.by(Sort.Order.desc("是否置顶"), Sort.Order.desc("创建时间"));
        PageRequest 分页请求 = PageRequest.of(页码 - 1, 每页大小, 排序);

        Page<DiscussionPost> 分页结果;
        if (版块ID != null && 版块ID > 0) {
            if (关键词 != null && !关键词.isBlank()) {
                分页结果 = 讨论仓储.findBy版块IDAnd标题Containing(版块ID, 关键词, 分页请求);
            } else {
                分页结果 = 讨论仓储.findBy版块ID(版块ID, 分页请求);
            }
        } else {
            if (关键词 != null && !关键词.isBlank()) {
                分页结果 = 讨论仓储.findBy标题Containing(关键词, 分页请求);
            } else {
                分页结果 = 讨论仓储.findAll(分页请求);
            }
        }

        Map<Long, String> 用户姓名映射 = 批量获取用户姓名(分页结果.getContent());

        List<Map<String, Object>> 列表 = 分页结果.getContent().stream()
                .map(p -> 转为摘要映射(p, 用户姓名映射))
                .collect(Collectors.toList());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 分页结果.getTotalElements());
        结果.put("总页数", 分页结果.getTotalPages());
        结果.put("当前页", 页码);
        结果.put("列表", 列表);
        return 结果;
    }

    @Transactional
    public Map<String, Object> 获取帖子详情(Long 帖子ID) {
        DiscussionPost 帖子 = 讨论仓储.findById(帖子ID)
                .orElseThrow(() -> new BusinessException(ResultCode.帖子不存在));
        讨论仓储.increment浏览数(帖子ID);
        // Re-read after increment (clearAutomatically clears EM, so this gets fresh data)
        帖子 = 讨论仓储.findById(帖子ID).get();

        Map<Long, String> 用户姓名映射 = 批量获取用户姓名(List.of(帖子));
        Map<String, Object> 详情 = 转为详情映射(帖子, 用户姓名映射);
        return 详情;
    }

    @Transactional
    public void 删除帖子(Long 帖子ID, Long 用户ID, boolean 是否管理员) {
        DiscussionPost 帖子 = 讨论仓储.findById(帖子ID)
                .orElseThrow(() -> new BusinessException(ResultCode.帖子不存在));
        if (!帖子.get用户ID().equals(用户ID) && !是否管理员) {
            throw new BusinessException(ResultCode.禁止访问);
        }
        讨论仓储.delete(帖子);
        log.info("讨论帖已删除: id={}", 帖子ID);
    }

    public List<Map<String, Object>> 获取版块列表() {
        return DiscussionSection.获取所有版块();
    }

    private Map<String, Object> 转为摘要映射(DiscussionPost 帖子, Map<Long, String> 用户姓名映射) {
        Map<String, Object> 映射 = new HashMap<>();
        映射.put("帖子ID", 帖子.getId());
        映射.put("版块ID", 帖子.get版块ID());
        String 版块名称 = "";
        try {
            版块名称 = DiscussionSection.根据ID(帖子.get版块ID().intValue()).get版块名称();
        } catch (Exception ignored) {}
        映射.put("版块名称", 版块名称);
        映射.put("用户ID", 帖子.get用户ID());
        映射.put("用户姓名", 用户姓名映射.getOrDefault(帖子.get用户ID(), "未知"));
        映射.put("标题", 帖子.get标题());
        映射.put("是否置顶", 帖子.get是否置顶());
        映射.put("浏览数", 帖子.get浏览数());
        映射.put("创建时间", 帖子.get创建时间());
        映射.put("更新时间", 帖子.get更新时间());
        return 映射;
    }

    private Map<String, Object> 转为详情映射(DiscussionPost 帖子, Map<Long, String> 用户姓名映射) {
        Map<String, Object> 映射 = 转为摘要映射(帖子, 用户姓名映射);
        映射.put("内容", 帖子.get内容());
        return 映射;
    }

    private Map<Long, String> 批量获取用户姓名(List<DiscussionPost> 帖子列表) {
        Set<Long> 用户ID集合 = 帖子列表.stream()
                .map(DiscussionPost::get用户ID)
                .collect(Collectors.toSet());
        if (用户ID集合.isEmpty()) {
            return Map.of();
        }
        return 用户仓储.findAllById(用户ID集合).stream()
                .collect(Collectors.toMap(User::getId, User::get姓名));
    }
}
