package com.campus.social.controller;

import com.campus.common.result.Result;
import com.campus.social.service.CommentService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class CommentController {

    private final CommentService 评论服务;

    public CommentController(CommentService 评论服务) {
        this.评论服务 = 评论服务;
    }

    @PostMapping("/resources/{资源ID}/comments")
    public Result<Map<String, Object>> 发表评论(@PathVariable Long 资源ID, @RequestBody Map<String, Object> 请求体) {
        Long 用户ID = 获取当前用户ID();
        String 内容 = (String) 请求体.get("内容");
        Long 父级ID = 请求体.get("父级ID") != null ? Long.valueOf(请求体.get("父级ID").toString()) : null;
        Map<String, Object> 结果 = 评论服务.添加评论(资源ID, 用户ID, 内容, 父级ID);
        return Result.成功(结果);
    }

    @GetMapping("/resources/{资源ID}/comments")
    public Result<Map<String, Object>> 获取评论列表(@PathVariable Long 资源ID,
                                            @RequestParam(defaultValue = "1") int 页码,
                                            @RequestParam(defaultValue = "10") int 每页大小) {
        Map<String, Object> 结果 = 评论服务.获取资源评论(资源ID, 页码, 每页大小);
        return Result.成功(结果);
    }

    @DeleteMapping("/comments/{评论ID}")
    public Result<Void> 删除评论(@PathVariable Long 评论ID) {
        Long 用户ID = 获取当前用户ID();
        boolean 是否管理员 = 当前用户是否管理员();
        评论服务.删除评论(评论ID, 用户ID, 是否管理员);
        return Result.成功();
    }

    @PostMapping("/comments/{评论ID}/like")
    public Result<Map<String, Object>> 点赞评论(@PathVariable Long 评论ID) {
        Long 用户ID = 获取当前用户ID();
        Map<String, Object> 结果 = 评论服务.点赞评论(评论ID, 用户ID);
        return Result.成功(结果);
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
