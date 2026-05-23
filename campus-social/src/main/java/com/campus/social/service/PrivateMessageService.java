package com.campus.social.service;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.common.util.SnowflakeIdGenerator;
import com.campus.social.entity.PrivateMessage;
import com.campus.social.repository.PrivateMessageRepository;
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
public class PrivateMessageService {

    private static final Logger log = LoggerFactory.getLogger(PrivateMessageService.class);

    private final PrivateMessageRepository 私信仓储;
    private final UserRepository 用户仓储;
    private final SnowflakeIdGenerator id生成器 = new SnowflakeIdGenerator(6);

    public PrivateMessageService(PrivateMessageRepository 私信仓储, UserRepository 用户仓储) {
        this.私信仓储 = 私信仓储;
        this.用户仓储 = 用户仓储;
    }

    @Transactional
    public Map<String, Object> 发送私信(Long 发送者ID, Long 接收者ID, String 内容) {
        if (内容 == null || 内容.isBlank()) {
            throw new BusinessException(ResultCode.内容不能为空);
        }
        if (发送者ID.equals(接收者ID)) {
            throw new BusinessException(ResultCode.参数错误);
        }
        PrivateMessage 消息 = new PrivateMessage();
        消息.setId(id生成器.生成ID());
        消息.set发送者ID(发送者ID);
        消息.set接收者ID(接收者ID);
        消息.set内容(内容.trim());
        消息 = 私信仓储.save(消息);

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("消息ID", 消息.getId());
        结果.put("创建时间", 消息.get创建时间());
        return 结果;
    }

    public Map<String, Object> 获取会话列表(Long 用户ID) {
        List<PrivateMessage> 所有消息 = 私信仓储.findAllBy用户ID(用户ID);

        // Group by conversation partner, keep the latest message per partner
        Map<Long, PrivateMessage> 会话分组 = new HashMap<>();
        for (PrivateMessage msg : 所有消息) {
            Long 对方ID = msg.get发送者ID().equals(用户ID) ? msg.get接收者ID() : msg.get发送者ID();
            if (!会话分组.containsKey(对方ID) || msg.get创建时间().isAfter(会话分组.get(对方ID).get创建时间())) {
                会话分组.put(对方ID, msg);
            }
        }

        // Batch-fetch user names
        Map<Long, String> 用户姓名映射 = 批量获取用户姓名(会话分组.keySet());

        // Count unread per conversation
        List<Map<String, Object>> 列表 = new ArrayList<>();
        for (Map.Entry<Long, PrivateMessage> entry : 会话分组.entrySet()) {
            Long 对方ID = entry.getKey();
            PrivateMessage 最新消息 = entry.getValue();
            Map<String, Object> 项 = new HashMap<>();
            项.put("对方用户ID", 对方ID);
            项.put("对方用户姓名", 用户姓名映射.getOrDefault(对方ID, "未知"));
            项.put("最后一条内容", 最新消息.get内容().length() > 50 ? 最新消息.get内容().substring(0, 50) + "..." : 最新消息.get内容());
            项.put("最后消息时间", 最新消息.get创建时间());
            // Count unread messages from this partner
            long 未读数 = 所有消息.stream()
                    .filter(m -> m.get发送者ID().equals(对方ID) && m.get接收者ID().equals(用户ID) && !m.get是否已读())
                    .count();
            项.put("未读数", 未读数);
            列表.add(项);
        }

        // Sort by latest message time desc
        列表.sort((a, b) -> ((java.time.LocalDateTime) b.get("最后消息时间")).compareTo((java.time.LocalDateTime) a.get("最后消息时间")));

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("列表", 列表);
        return 结果;
    }

    @Transactional
    public Map<String, Object> 获取会话消息(Long 用户ID, Long 对方用户ID, int 页码, int 每页大小) {
        PageRequest 分页请求 = PageRequest.of(页码 - 1, 每页大小);
        Page<PrivateMessage> 分页结果 = 私信仓储.findConversation(用户ID, 对方用户ID, 分页请求);

        // Mark incoming messages as read
        私信仓储.markAsRead(用户ID, 对方用户ID);

        Set<Long> 所有IDs = new HashSet<>();
        分页结果.getContent().forEach(m -> {
            所有IDs.add(m.get发送者ID());
            所有IDs.add(m.get接收者ID());
        });
        Map<Long, String> 用户姓名映射 = 批量获取用户姓名(所有IDs);

        List<Map<String, Object>> 列表 = 分页结果.getContent().stream()
                .map(m -> {
                    Map<String, Object> 项 = new HashMap<>();
                    项.put("消息ID", m.getId());
                    项.put("发送者ID", m.get发送者ID());
                    项.put("发送者姓名", 用户姓名映射.getOrDefault(m.get发送者ID(), "未知"));
                    项.put("接收者ID", m.get接收者ID());
                    项.put("内容", m.get内容());
                    项.put("是否已读", m.get是否已读());
                    项.put("创建时间", m.get创建时间());
                    return 项;
                })
                .collect(Collectors.toList());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 分页结果.getTotalElements());
        结果.put("总页数", 分页结果.getTotalPages());
        结果.put("当前页", 页码);
        结果.put("列表", 列表);
        return 结果;
    }

    public Map<String, Object> 获取未读消息数(Long 用户ID) {
        Map<String, Object> 结果 = new HashMap<>();
        结果.put("未读数", 私信仓储.countBy接收者IDAnd是否已读False(用户ID));
        return 结果;
    }

    private Map<Long, String> 批量获取用户姓名(Set<Long> 用户ID集合) {
        if (用户ID集合.isEmpty()) {
            return Map.of();
        }
        return 用户仓储.findAllById(用户ID集合).stream()
                .collect(Collectors.toMap(User::getId, User::get姓名));
    }
}
