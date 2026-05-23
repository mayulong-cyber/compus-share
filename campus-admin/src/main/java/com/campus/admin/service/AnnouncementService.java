package com.campus.admin.service;

import com.campus.admin.entity.Announcement;
import com.campus.admin.repository.AnnouncementRepository;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.common.util.SnowflakeIdGenerator;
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
public class AnnouncementService {

    private static final Logger log = LoggerFactory.getLogger(AnnouncementService.class);

    private final AnnouncementRepository 公告仓储;
    private final UserRepository 用户仓储;
    private final SnowflakeIdGenerator id生成器 = new SnowflakeIdGenerator(8);

    public AnnouncementService(AnnouncementRepository 公告仓储, UserRepository 用户仓储) {
        this.公告仓储 = 公告仓储;
        this.用户仓储 = 用户仓储;
    }

    public Map<String, Object> 获取公告列表(int 页码, int 每页大小) {
        PageRequest 分页请求 = PageRequest.of(页码 - 1, 每页大小);
        Page<Announcement> 分页结果 = 公告仓储.findByOrderBy是否置顶Desc创建时间Desc(分页请求);

        Map<Long, String> 用户姓名映射 = 批量获取用户姓名(分页结果.getContent());

        List<Map<String, Object>> 列表 = 分页结果.getContent().stream()
                .map(a -> 转为摘要映射(a, 用户姓名映射))
                .collect(Collectors.toList());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 分页结果.getTotalElements());
        结果.put("总页数", 分页结果.getTotalPages());
        结果.put("当前页", 页码);
        结果.put("列表", 列表);
        return 结果;
    }

    public Map<String, Object> 获取公告详情(Long 公告ID) {
        Announcement 公告 = 公告仓储.findById(公告ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));

        String 发布者姓名 = 用户仓储.findById(公告.get发布者ID())
                .map(User::get姓名)
                .orElse("未知");

        Map<String, Object> 结果 = 转为摘要映射(公告, Map.of(公告.get发布者ID(), 发布者姓名));
        结果.put("内容", 公告.get内容());
        return 结果;
    }

    @Transactional
    public Map<String, Object> 创建公告(Long 发布者ID, String 标题, String 内容, Boolean 是否置顶) {
        if (标题 == null || 标题.isBlank() || 内容 == null || 内容.isBlank()) {
            throw new BusinessException(ResultCode.内容不能为空);
        }

        Announcement 公告 = new Announcement();
        公告.setId(id生成器.生成ID());
        公告.set标题(标题.trim());
        公告.set内容(内容.trim());
        公告.set是否置顶(是否置顶 != null && 是否置顶);
        公告.set发布者ID(发布者ID);
        公告 = 公告仓储.save(公告);

        log.info("公告已创建: id={}, 标题={}", 公告.getId(), 标题);

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("公告ID", 公告.getId());
        结果.put("创建时间", 公告.get创建时间());
        return 结果;
    }

    @Transactional
    public void 更新公告(Long 公告ID, String 标题, String 内容, Boolean 是否置顶) {
        Announcement 公告 = 公告仓储.findById(公告ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));

        if (标题 != null && !标题.isBlank()) 公告.set标题(标题.trim());
        if (内容 != null && !内容.isBlank()) 公告.set内容(内容.trim());
        if (是否置顶 != null) 公告.set是否置顶(是否置顶);

        公告仓储.save(公告);
        log.info("公告已更新: id={}", 公告ID);
    }

    @Transactional
    public void 删除公告(Long 公告ID) {
        if (!公告仓储.existsById(公告ID)) {
            throw new BusinessException(ResultCode.资源不存在);
        }
        公告仓储.deleteById(公告ID);
        log.info("公告已删除: id={}", 公告ID);
    }

    private Map<String, Object> 转为摘要映射(Announcement 公告, Map<Long, String> 用户姓名映射) {
        Map<String, Object> 映射 = new HashMap<>();
        映射.put("公告ID", 公告.getId());
        映射.put("标题", 公告.get标题());
        映射.put("是否置顶", 公告.get是否置顶());
        映射.put("发布者ID", 公告.get发布者ID());
        映射.put("发布者姓名", 用户姓名映射.getOrDefault(公告.get发布者ID(), "未知"));
        映射.put("创建时间", 公告.get创建时间());
        return 映射;
    }

    private Map<Long, String> 批量获取用户姓名(List<Announcement> 公告列表) {
        Set<Long> 发布者ID集合 = 公告列表.stream()
                .map(Announcement::get发布者ID)
                .collect(Collectors.toSet());
        if (发布者ID集合.isEmpty()) {
            return Map.of();
        }
        return 用户仓储.findAllById(发布者ID集合).stream()
                .collect(Collectors.toMap(User::getId, User::get姓名));
    }
}
