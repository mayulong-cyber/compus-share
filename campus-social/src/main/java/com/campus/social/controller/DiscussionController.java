package com.campus.social.controller;

import com.campus.common.result.Result;
import com.campus.social.service.DiscussionService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DiscussionController {

    private final DiscussionService 讨论服务;

    public DiscussionController(DiscussionService 讨论服务) {
        this.讨论服务 = 讨论服务;
    }

    @PostMapping("/discussions")
    public Result<Map<String, Object>> 发布帖子(@RequestBody Map<String, Object> 请求体) {
        Long 用户ID = 获取当前用户ID();
        long 版块ID = Long.parseLong(请求体.get("版块ID").toString());
        String 标题 = (String) 请求体.get("标题");
        String 内容 = (String) 请求体.get("内容");
        Map<String, Object> 结果 = 讨论服务.发布帖子(版块ID, 用户ID, 标题, 内容);
        return Result.成功(结果);
    }

    @GetMapping("/discussions")
    public Result<Map<String, Object>> 获取帖子列表(@RequestParam(required = false) Long 版块ID,
                                             @RequestParam(defaultValue = "1") int 页码,
                                             @RequestParam(defaultValue = "10") int 每页大小,
                                             @RequestParam(required = false) String 关键词) {
        Map<String, Object> 结果 = 讨论服务.获取帖子列表(版块ID, 页码, 每页大小, 关键词);
        return Result.成功(结果);
    }

    @GetMapping("/discussions/{id}")
    public Result<Map<String, Object>> 获取帖子详情(@PathVariable Long id) {
        Map<String, Object> 结果 = 讨论服务.获取帖子详情(id);
        return Result.成功(结果);
    }

    @DeleteMapping("/discussions/{id}")
    public Result<Void> 删除帖子(@PathVariable Long id) {
        Long 用户ID = 获取当前用户ID();
        boolean 是否管理员 = 当前用户是否管理员();
        讨论服务.删除帖子(id, 用户ID, 是否管理员);
        return Result.成功();
    }

    @GetMapping("/discussions/sections")
    public Result<List<Map<String, Object>>> 获取版块列表() {
        return Result.成功(讨论服务.获取版块列表());
    }

    private Long 获取当前用户ID() {
        Authentication 认证 = SecurityContextHolder.getContext().getAuthentication();
        return Long.valueOf(认证.getName());
    }

    private boolean 当前用户是否管理员() {
        Authentication 认证 = SecurityContextHolder.getContext().getAuthentication();
        return 认证.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_管理员"));
    }
}
