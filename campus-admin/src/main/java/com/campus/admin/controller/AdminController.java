package com.campus.admin.controller;

import com.campus.admin.service.AdminService;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService 管理服务;

    public AdminController(AdminService 管理服务) {
        this.管理服务 = 管理服务;
    }

    // ========== 用户管理 ==========

    @GetMapping("/users")
    public Result<Map<String, Object>> 用户列表(
            @RequestParam(defaultValue = "1") int 页码,
            @RequestParam(defaultValue = "10") int 每页大小,
            @RequestParam(required = false) String 关键词,
            @RequestParam(required = false) String 角色,
            @RequestParam(required = false) String 状态) {
        要求管理员();
        Map<String, Object> 结果 = 管理服务.获取用户列表(页码, 每页大小, 关键词, 角色, 状态);
        return Result.成功(结果);
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> 更新用户状态(@PathVariable Long id, @RequestBody Map<String, String> 请求体) {
        要求管理员();
        String 状态 = 请求体.get("状态");
        管理服务.更新用户状态(id, 状态);
        return Result.成功();
    }

    // ========== 资源审核 ==========

    @GetMapping("/resources/audit")
    public Result<Map<String, Object>> 审核资源列表(
            @RequestParam(defaultValue = "1") int 页码,
            @RequestParam(defaultValue = "10") int 每页大小) {
        要求管理员();
        Map<String, Object> 结果 = 管理服务.获取审核资源列表(页码, 每页大小);
        return Result.成功(结果);
    }

    @PutMapping("/resources/{id}/audit")
    public Result<Void> 审核资源(@PathVariable Long id, @RequestBody Map<String, Object> 请求体) {
        要求管理员();
        boolean 通过 = (Boolean) 请求体.getOrDefault("通过", true);
        管理服务.审核资源(id, 通过);
        return Result.成功();
    }

    // ========== 统计面板 ==========

    @GetMapping("/statistics")
    public Result<Map<String, Object>> 统计数据() {
        要求管理员();
        Map<String, Object> 结果 = 管理服务.获取统计数据();
        return Result.成功(结果);
    }

    private void 要求管理员() {
        Authentication 认证 = SecurityContextHolder.getContext().getAuthentication();
        boolean 是否管理员 = 认证.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_管理员"));
        if (!是否管理员) {
            throw new BusinessException(ResultCode.禁止访问);
        }
    }
}
