package com.campus.user.controller;

import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import com.campus.user.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户控制器：登录、个人信息、用户主页、令牌刷新、退出
 */
@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService 用户服务;

    public UserController(UserService 用户服务) {
        this.用户服务 = 用户服务;
    }

    /**
     * 登录接口 — 无需认证
     */
    @PostMapping("/auth/login")
    public Result<Map<String, Object>> 登录(@RequestBody Map<String, String> 请求体) {
        String 账号 = 请求体.get("账号");
        String 密码 = 请求体.get("密码");
        if (账号 == null || 密码 == null) {
            return Result.失败(ResultCode.参数错误);
        }
        Map<String, Object> 登录结果 = 用户服务.登录(账号, 密码);
        return Result.成功(登录结果);
    }

    /**
     * 刷新访问令牌 — 无需认证
     */
    @PostMapping("/auth/refresh")
    public Result<Map<String, Object>> 刷新令牌(@RequestBody Map<String, String> 请求体) {
        String 刷新令牌 = 请求体.get("刷新令牌");
        if (刷新令牌 == null) {
            return Result.失败(ResultCode.参数错误);
        }
        Map<String, Object> 结果 = 用户服务.刷新令牌(刷新令牌);
        return Result.成功(结果);
    }

    /**
     * 退出登录 — 需要认证
     */
    @PostMapping("/auth/logout")
    public Result<Void> 退出登录(@RequestHeader("Authorization") String 认证头) {
        if (认证头 != null && 认证头.startsWith("Bearer ")) {
            String 令牌 = 认证头.substring(7);
            用户服务.退出登录(令牌);
        }
        return Result.成功();
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/user/profile")
    public Result<Map<String, Object>> 获取个人信息() {
        Long 用户ID = 获取当前用户ID();
        Map<String, Object> 用户信息 = 用户服务.获取个人信息(用户ID);
        return Result.成功(用户信息);
    }

    /**
     * 获取用户主页（公开）
     */
    @GetMapping("/user/homepage/{id}")
    public Result<Map<String, Object>> 获取用户主页(@PathVariable Long id) {
        Map<String, Object> 主页数据 = 用户服务.获取用户主页(id);
        return Result.成功(主页数据);
    }

    /**
     * 从 SecurityContext 中提取当前登录用户 ID
     */
    private Long 获取当前用户ID() {
        Authentication 认证 = SecurityContextHolder.getContext().getAuthentication();
        if (认证 == null || !认证.isAuthenticated()) {
            throw new RuntimeException("未登录");
        }
        return Long.valueOf(认证.getName());
    }
}
