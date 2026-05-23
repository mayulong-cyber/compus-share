package com.campus.resource.controller;

import com.campus.common.result.Result;
import com.campus.resource.service.FavoriteService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class FavoriteController {

    private final FavoriteService 收藏服务;

    public FavoriteController(FavoriteService 收藏服务) {
        this.收藏服务 = 收藏服务;
    }

    @PostMapping("/favorites/{资源ID}")
    public Result<Map<String, Object>> 收藏资源(@PathVariable Long 资源ID) {
        Long 用户ID = 获取当前用户ID();
        Map<String, Object> 结果 = 收藏服务.收藏资源(用户ID, 资源ID);
        return Result.成功(结果);
    }

    @DeleteMapping("/favorites/{资源ID}")
    public Result<Void> 取消收藏(@PathVariable Long 资源ID) {
        Long 用户ID = 获取当前用户ID();
        收藏服务.取消收藏(用户ID, 资源ID);
        return Result.成功();
    }

    @GetMapping("/favorites/status")
    public Result<Map<String, Object>> 检查收藏状态(@RequestParam Long 资源ID) {
        Long 用户ID = 获取当前用户ID();
        Map<String, Object> 结果 = 收藏服务.是否已收藏(用户ID, 资源ID);
        return Result.成功(结果);
    }

    @GetMapping("/user/favorites")
    public Result<Map<String, Object>> 我的收藏(@RequestParam(defaultValue = "1") int 页码,
                                               @RequestParam(defaultValue = "10") int 每页大小) {
        Long 用户ID = 获取当前用户ID();
        Map<String, Object> 结果 = 收藏服务.获取用户收藏列表(用户ID, 页码, 每页大小);
        return Result.成功(结果);
    }

    private Long 获取当前用户ID() {
        Authentication 认证 = SecurityContextHolder.getContext().getAuthentication();
        return Long.valueOf(认证.getName());
    }
}
