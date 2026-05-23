package com.campus.admin.controller;

import com.campus.admin.service.AnnouncementService;
import com.campus.common.result.Result;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AnnouncementController {

    private final AnnouncementService 公告服务;

    public AnnouncementController(AnnouncementService 公告服务) {
        this.公告服务 = 公告服务;
    }

    @GetMapping("/announcements")
    public Result<Map<String, Object>> 公告列表(
            @RequestParam(defaultValue = "1") int 页码,
            @RequestParam(defaultValue = "10") int 每页大小) {
        Map<String, Object> 结果 = 公告服务.获取公告列表(页码, 每页大小);
        return Result.成功(结果);
    }

    @GetMapping("/announcements/{id}")
    public Result<Map<String, Object>> 公告详情(@PathVariable Long id) {
        Map<String, Object> 结果 = 公告服务.获取公告详情(id);
        return Result.成功(结果);
    }

    @PostMapping("/announcements")
    public Result<Map<String, Object>> 创建公告(@RequestBody Map<String, Object> 请求体) {
        要求管理员();
        Long 发布者ID = 获取当前用户ID();
        String 标题 = (String) 请求体.get("标题");
        String 内容 = (String) 请求体.get("内容");
        Boolean 是否置顶 = (Boolean) 请求体.get("是否置顶");
        Map<String, Object> 结果 = 公告服务.创建公告(发布者ID, 标题, 内容, 是否置顶);
        return Result.成功(结果);
    }

    @PutMapping("/announcements/{id}")
    public Result<Void> 更新公告(@PathVariable Long id, @RequestBody Map<String, Object> 请求体) {
        要求管理员();
        String 标题 = (String) 请求体.get("标题");
        String 内容 = (String) 请求体.get("内容");
        Boolean 是否置顶 = (Boolean) 请求体.get("是否置顶");
        公告服务.更新公告(id, 标题, 内容, 是否置顶);
        return Result.成功();
    }

    @DeleteMapping("/announcements/{id}")
    public Result<Void> 删除公告(@PathVariable Long id) {
        要求管理员();
        公告服务.删除公告(id);
        return Result.成功();
    }

    private Long 获取当前用户ID() {
        Authentication 认证 = SecurityContextHolder.getContext().getAuthentication();
        return Long.valueOf(认证.getName());
    }

    private void 要求管理员() {
        Authentication 认证 = SecurityContextHolder.getContext().getAuthentication();
        boolean 是否管理员 = 认证.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_管理员"));
        if (!是否管理员) {
            throw new com.campus.common.exception.BusinessException(
                    com.campus.common.result.ResultCode.禁止访问);
        }
    }
}
