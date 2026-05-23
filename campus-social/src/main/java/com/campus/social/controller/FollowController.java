package com.campus.social.controller;

import com.campus.common.result.Result;
import com.campus.social.service.FollowService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class FollowController {

    private final FollowService 关注服务;

    public FollowController(FollowService 关注服务) {
        this.关注服务 = 关注服务;
    }

    @PostMapping("/follow/{被关注者ID}")
    public Result<Map<String, Object>> 关注用户(@PathVariable Long 被关注者ID) {
        Long 关注者ID = 获取当前用户ID();
        Map<String, Object> 结果 = 关注服务.关注用户(关注者ID, 被关注者ID);
        return Result.成功(结果);
    }

    @DeleteMapping("/follow/{被关注者ID}")
    public Result<Void> 取消关注(@PathVariable Long 被关注者ID) {
        Long 关注者ID = 获取当前用户ID();
        关注服务.取消关注(关注者ID, 被关注者ID);
        return Result.成功();
    }

    @GetMapping("/follow/status")
    public Result<Map<String, Object>> 检查关注状态(@RequestParam Long 被关注者ID) {
        Long 关注者ID = 获取当前用户ID();
        Map<String, Object> 结果 = 关注服务.是否已关注(关注者ID, 被关注者ID);
        return Result.成功(结果);
    }

    @GetMapping("/follow/following")
    public Result<Map<String, Object>> 获取关注列表(@RequestParam Long 用户ID,
                                            @RequestParam(defaultValue = "1") int 页码,
                                            @RequestParam(defaultValue = "10") int 每页大小) {
        Map<String, Object> 结果 = 关注服务.获取关注列表(用户ID, 页码, 每页大小);
        return Result.成功(结果);
    }

    @GetMapping("/follow/followers")
    public Result<Map<String, Object>> 获取粉丝列表(@RequestParam Long 用户ID,
                                            @RequestParam(defaultValue = "1") int 页码,
                                            @RequestParam(defaultValue = "10") int 每页大小) {
        Map<String, Object> 结果 = 关注服务.获取粉丝列表(用户ID, 页码, 每页大小);
        return Result.成功(结果);
    }

    @GetMapping("/social/user-stats/{用户ID}")
    public Result<Map<String, Object>> 获取用户社交统计(@PathVariable Long 用户ID) {
        Map<String, Object> 统计 = 关注服务.获取用户社交统计(用户ID);
        return Result.成功(统计);
    }

    private Long 获取当前用户ID() {
        Authentication 认证 = SecurityContextHolder.getContext().getAuthentication();
        return Long.valueOf(认证.getName());
    }
}
