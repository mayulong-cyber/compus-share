package com.campus.social.service;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.common.util.SnowflakeIdGenerator;
import com.campus.social.entity.Comment;
import com.campus.social.repository.CommentRepository;
import com.campus.user.entity.User;
import com.campus.user.repository.UserRepository;
import com.campus.user.service.PointsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentService {

    private static final Logger log = LoggerFactory.getLogger(CommentService.class);

    private final CommentRepository 评论仓储;
    private final UserRepository 用户仓储;
    private final PointsService 积分服务;
    private final SnowflakeIdGenerator id生成器 = new SnowflakeIdGenerator(3);

    public CommentService(CommentRepository 评论仓储, UserRepository 用户仓储, PointsService 积分服务) {
        this.评论仓储 = 评论仓储;
        this.用户仓储 = 用户仓储;
        this.积分服务 = 积分服务;
    }

    @Transactional
    public Map<String, Object> 添加评论(Long 资源ID, Long 用户ID, String 内容, Long 父级ID) {
        if (内容 == null || 内容.isBlank()) {
            throw new BusinessException(ResultCode.内容不能为空);
        }
        if (父级ID != null) {
            评论仓储.findById(父级ID)
                    .orElseThrow(() -> new BusinessException(ResultCode.评论不存在));
        }
        Comment 评论 = new Comment();
        评论.setId(id生成器.生成ID());
        评论.set资源ID(资源ID);
        评论.set用户ID(用户ID);
        评论.set内容(内容.trim());
        评论.set父级ID(父级ID);
        评论.set点赞数(0);
        评论 = 评论仓储.save(评论);

        积分服务.增加积分(用户ID, 1, "发表评论");

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("评论ID", 评论.getId());
        结果.put("创建时间", 评论.get创建时间());
        return 结果;
    }

    public Map<String, Object> 获取资源评论(Long 资源ID, int 页码, int 每页大小) {
        PageRequest 分页请求 = PageRequest.of(页码 - 1, 每页大小);
        Page<Comment> 顶级评论页 = 评论仓储.findTopLevelBy资源ID(资源ID, 分页请求);

        List<Comment> 顶级评论列表 = 顶级评论页.getContent();

        // 批量查询所有顶级评论的回复
        List<Long> 顶级IDs = 顶级评论列表.stream().map(Comment::getId).collect(Collectors.toList());
        Map<Long, List<Comment>> 回复映射 = new HashMap<>();
        if (!顶级IDs.isEmpty()) {
            List<Comment> 所有回复 = 评论仓储.findBy父级IDIn(顶级IDs);
            回复映射 = 所有回复.stream()
                    .collect(Collectors.groupingBy(Comment::get父级ID));
        }

        // 批量获取用户姓名
        Set<Long> 所有用户IDs = new HashSet<>();
        顶级评论列表.forEach(c -> 所有用户IDs.add(c.get用户ID()));
        回复映射.values().forEach(list -> list.forEach(c -> 所有用户IDs.add(c.get用户ID())));
        Map<Long, String> 用户姓名映射 = 批量获取用户姓名(所有用户IDs);

        // 构建嵌套列表
        List<Map<String, Object>> 列表 = new ArrayList<>();
        for (Comment 父评论 : 顶级评论列表) {
            Map<String, Object> 父节点 = 转为评论映射(父评论, 用户姓名映射);
            List<Comment> 子评论列表 = 回复映射.getOrDefault(父评论.getId(), List.of());
            List<Map<String, Object>> 回复列表 = 子评论列表.stream()
                    .map(r -> 转为评论映射(r, 用户姓名映射))
                    .collect(Collectors.toList());
            父节点.put("回复列表", 回复列表);
            列表.add(父节点);
        }

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 顶级评论页.getTotalElements());
        结果.put("总页数", 顶级评论页.getTotalPages());
        结果.put("当前页", 页码);
        结果.put("列表", 列表);
        return 结果;
    }

    @Transactional
    public Map<String, Object> 点赞评论(Long 评论ID, Long 用户ID) {
        Comment 评论 = 评论仓储.findById(评论ID)
                .orElseThrow(() -> new BusinessException(ResultCode.评论不存在));
        评论.set点赞数(评论.get点赞数() + 1);
        评论仓储.save(评论);
        Map<String, Object> 结果 = new HashMap<>();
        结果.put("点赞数", 评论.get点赞数());
        return 结果;
    }

    @Transactional
    public void 删除评论(Long 评论ID, Long 用户ID, boolean 是否管理员) {
        Comment 评论 = 评论仓储.findById(评论ID)
                .orElseThrow(() -> new BusinessException(ResultCode.评论不存在));
        if (!评论.get用户ID().equals(用户ID) && !是否管理员) {
            throw new BusinessException(ResultCode.禁止访问);
        }
        评论仓储.delete(评论);
        log.info("评论已删除: id={}", 评论ID);
    }

    private Map<String, Object> 转为评论映射(Comment 评论, Map<Long, String> 用户姓名映射) {
        Map<String, Object> 映射 = new HashMap<>();
        映射.put("评论ID", 评论.getId());
        映射.put("资源ID", 评论.get资源ID());
        映射.put("用户ID", 评论.get用户ID());
        映射.put("用户姓名", 用户姓名映射.getOrDefault(评论.get用户ID(), "未知"));
        映射.put("内容", 评论.get内容());
        映射.put("点赞数", 评论.get点赞数());
        映射.put("父级ID", 评论.get父级ID());
        映射.put("创建时间", 评论.get创建时间());
        return 映射;
    }

    private Map<Long, String> 批量获取用户姓名(Set<Long> 用户ID集合) {
        if (用户ID集合.isEmpty()) {
            return Map.of();
        }
        return 用户仓储.findAllById(用户ID集合).stream()
                .collect(Collectors.toMap(User::getId, User::get姓名));
    }
}
