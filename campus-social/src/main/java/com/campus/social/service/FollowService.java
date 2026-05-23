package com.campus.social.service;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.common.util.SnowflakeIdGenerator;
import com.campus.social.entity.Follow;
import com.campus.social.repository.FollowRepository;
import com.campus.user.entity.User;
import com.campus.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FollowService {

    private static final Logger log = LoggerFactory.getLogger(FollowService.class);

    private final FollowRepository 关注仓储;
    private final UserRepository 用户仓储;
    private final SnowflakeIdGenerator id生成器 = new SnowflakeIdGenerator(5);

    public FollowService(FollowRepository 关注仓储, UserRepository 用户仓储) {
        this.关注仓储 = 关注仓储;
        this.用户仓储 = 用户仓储;
    }

    @Transactional
    public Map<String, Object> 关注用户(Long 关注者ID, Long 被关注者ID) {
        if (关注者ID.equals(被关注者ID)) {
            throw new BusinessException(ResultCode.不能关注自己);
        }
        if (关注仓储.existsBy关注者IDAnd被关注者ID(关注者ID, 被关注者ID)) {
            throw new BusinessException(ResultCode.关注已存在);
        }
        Follow 关注 = new Follow();
        关注.setId(id生成器.生成ID());
        关注.set关注者ID(关注者ID);
        关注.set被关注者ID(被关注者ID);
        关注 = 关注仓储.save(关注);

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("关注ID", 关注.getId());
        结果.put("创建时间", 关注.get创建时间());
        return 结果;
    }

    @Transactional
    public void 取消关注(Long 关注者ID, Long 被关注者ID) {
        if (!关注仓储.existsBy关注者IDAnd被关注者ID(关注者ID, 被关注者ID)) {
            throw new BusinessException(ResultCode.未关注该用户);
        }
        关注仓储.deleteBy关注者IDAnd被关注者ID(关注者ID, 被关注者ID);
    }

    public Map<String, Object> 是否已关注(Long 关注者ID, Long 被关注者ID) {
        Map<String, Object> 结果 = new HashMap<>();
        结果.put("已关注", 关注仓储.existsBy关注者IDAnd被关注者ID(关注者ID, 被关注者ID));
        return 结果;
    }

    public Map<String, Object> 获取关注列表(Long 用户ID, int 页码, int 每页大小) {
        PageRequest 分页请求 = PageRequest.of(页码 - 1, 每页大小);
        Page<Follow> 分页结果 = 关注仓储.findBy关注者ID(用户ID, 分页请求);

        Set<Long> 被关注者IDs = 分页结果.getContent().stream()
                .map(Follow::get被关注者ID)
                .collect(Collectors.toSet());
        Map<Long, String> 用户姓名映射 = 批量获取用户姓名(被关注者IDs);

        List<Map<String, Object>> 列表 = 分页结果.getContent().stream()
                .map(f -> {
                    Map<String, Object> 项 = new HashMap<>();
                    项.put("用户ID", f.get被关注者ID());
                    项.put("用户姓名", 用户姓名映射.getOrDefault(f.get被关注者ID(), "未知"));
                    项.put("关注时间", f.get创建时间());
                    return 项;
                })
                .collect(Collectors.toList());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 分页结果.getTotalElements());
        结果.put("总页数", 分页结果.getTotalPages());
        结果.put("列表", 列表);
        return 结果;
    }

    public Map<String, Object> 获取粉丝列表(Long 用户ID, int 页码, int 每页大小) {
        PageRequest 分页请求 = PageRequest.of(页码 - 1, 每页大小);
        Page<Follow> 分页结果 = 关注仓储.findBy被关注者ID(用户ID, 分页请求);

        Set<Long> 关注者IDs = 分页结果.getContent().stream()
                .map(Follow::get关注者ID)
                .collect(Collectors.toSet());
        Map<Long, String> 用户姓名映射 = 批量获取用户姓名(关注者IDs);

        List<Map<String, Object>> 列表 = 分页结果.getContent().stream()
                .map(f -> {
                    Map<String, Object> 项 = new HashMap<>();
                    项.put("用户ID", f.get关注者ID());
                    项.put("用户姓名", 用户姓名映射.getOrDefault(f.get关注者ID(), "未知"));
                    项.put("关注时间", f.get创建时间());
                    return 项;
                })
                .collect(Collectors.toList());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 分页结果.getTotalElements());
        结果.put("总页数", 分页结果.getTotalPages());
        结果.put("列表", 列表);
        return 结果;
    }

    public Map<String, Object> 获取用户社交统计(Long 用户ID) {
        Map<String, Object> 统计 = new HashMap<>();
        统计.put("关注数", 关注仓储.countBy关注者ID(用户ID));
        统计.put("粉丝数", 关注仓储.countBy被关注者ID(用户ID));
        return 统计;
    }

    private Map<Long, String> 批量获取用户姓名(Set<Long> 用户ID集合) {
        if (用户ID集合.isEmpty()) {
            return Map.of();
        }
        return 用户仓储.findAllById(用户ID集合).stream()
                .collect(Collectors.toMap(User::getId, User::get姓名));
    }
}
