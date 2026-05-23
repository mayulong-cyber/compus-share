package com.campus.social.controller;

import com.campus.common.result.Result;
import com.campus.social.service.PrivateMessageService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class PrivateMessageController {

    private final PrivateMessageService 私信服务;

    public PrivateMessageController(PrivateMessageService 私信服务) {
        this.私信服务 = 私信服务;
    }

    @PostMapping("/messages")
    public Result<Map<String, Object>> 发送私信(@RequestBody Map<String, Object> 请求体) {
        Long 发送者ID = 获取当前用户ID();
        long 接收者ID = Long.parseLong(请求体.get("接收者ID").toString());
        String 内容 = (String) 请求体.get("内容");
        Map<String, Object> 结果 = 私信服务.发送私信(发送者ID, 接收者ID, 内容);
        return Result.成功(结果);
    }

    @GetMapping("/messages/conversations")
    public Result<Map<String, Object>> 获取会话列表() {
        Long 用户ID = 获取当前用户ID();
        Map<String, Object> 结果 = 私信服务.获取会话列表(用户ID);
        return Result.成功(结果);
    }

    @GetMapping("/messages/with/{对方用户ID}")
    public Result<Map<String, Object>> 获取会话消息(@PathVariable Long 对方用户ID,
                                            @RequestParam(defaultValue = "1") int 页码,
                                            @RequestParam(defaultValue = "20") int 每页大小) {
        Long 用户ID = 获取当前用户ID();
        Map<String, Object> 结果 = 私信服务.获取会话消息(用户ID, 对方用户ID, 页码, 每页大小);
        return Result.成功(结果);
    }

    @GetMapping("/messages/unread/count")
    public Result<Map<String, Object>> 获取未读消息数() {
        Long 用户ID = 获取当前用户ID();
        Map<String, Object> 未读结果 = 私信服务.获取未读消息数(用户ID);
        return Result.成功(未读结果);
    }

    private Long 获取当前用户ID() {
        Authentication 认证 = SecurityContextHolder.getContext().getAuthentication();
        return Long.valueOf(认证.getName());
    }
}
