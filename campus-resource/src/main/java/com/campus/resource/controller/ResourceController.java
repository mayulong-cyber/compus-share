package com.campus.resource.controller;

import com.campus.common.result.Result;
import com.campus.resource.service.ResourceService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ResourceController {

    private final ResourceService 资源服务;

    public ResourceController(ResourceService 资源服务) {
        this.资源服务 = 资源服务;
    }

    @PostMapping("/resources/upload")
    public Result<Map<String, Object>> 上传资源(
            @RequestParam("文件") MultipartFile 文件,
            @RequestParam("标题") String 标题,
            @RequestParam("分类ID") Long 分类ID,
            @RequestParam(value = "描述", required = false) String 描述) {
        Long 用户ID = 获取当前用户ID();
        Map<String, Object> 结果 = 资源服务.上传资源(文件, 标题, 分类ID, 描述, 用户ID);
        return Result.成功(结果);
    }

    @GetMapping("/resources")
    public Result<Map<String, Object>> 资源列表(
            @RequestParam(defaultValue = "1") int 页码,
            @RequestParam(defaultValue = "12") int 每页大小,
            @RequestParam(required = false) Long 分类ID,
            @RequestParam(required = false) String 关键词) {
        Map<String, Object> 结果 = 资源服务.获取资源列表(页码, 每页大小, 分类ID, 关键词);
        return Result.成功(结果);
    }

    @GetMapping("/resources/{id}")
    public Result<Map<String, Object>> 资源详情(@PathVariable Long id) {
        Map<String, Object> 结果 = 资源服务.获取资源详情(id);
        return Result.成功(结果);
    }

    @PutMapping("/resources/{id}")
    public Result<Map<String, Object>> 更新资源(@PathVariable Long id,
                                                @RequestBody Map<String, Object> 请求体) {
        Long 用户ID = 获取当前用户ID();
        String 标题 = (String) 请求体.get("标题");
        Long 分类ID = 请求体.get("分类ID") != null ?
                Long.valueOf(请求体.get("分类ID").toString()) : null;
        String 描述 = (String) 请求体.get("描述");
        Map<String, Object> 结果 = 资源服务.更新资源(id, 用户ID, 标题, 分类ID, 描述);
        return Result.成功(结果);
    }

    @DeleteMapping("/resources/{id}")
    public Result<Void> 删除资源(@PathVariable Long id) {
        Long 用户ID = 获取当前用户ID();
        boolean 是否管理员 = 当前用户是否管理员();
        资源服务.删除资源(id, 用户ID, 是否管理员);
        return Result.成功();
    }

    @GetMapping("/resources/{id}/download")
    public ResponseEntity<Resource> 下载资源(@PathVariable Long id) {
        Map<String, Object> 下载信息 = 资源服务.准备下载并增加下载数(id);
        Path 文件路径 = (Path) 下载信息.get("文件路径");
        String 原始文件名 = (String) 下载信息.get("原始文件名");

        FileSystemResource 文件资源 = new FileSystemResource(文件路径);
        String 编码文件名 = URLEncoder.encode(原始文件名, StandardCharsets.UTF_8)
                .replace("+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + 编码文件名)
                .body(文件资源);
    }

    @GetMapping("/categories/tree")
    public Result<List<Map<String, Object>>> 分类树() {
        List<Map<String, Object>> 树 = 资源服务.获取分类树();
        return Result.成功(树);
    }

    @GetMapping("/categories")
    public Result<List<Map<String, Object>>> 所有分类() {
        List<Map<String, Object>> 列表 = 资源服务.获取所有分类();
        return Result.成功(列表);
    }

    @PostMapping("/resources/{id}/versions")
    public Result<Map<String, Object>> 上传新版本(@PathVariable Long id,
                                                @RequestParam("文件") MultipartFile 文件,
                                                @RequestParam(value = "更新说明", required = false) String 更新说明) {
        Long 用户ID = 获取当前用户ID();
        Map<String, Object> 结果 = 资源服务.上传新版本(id, 用户ID, 文件, 更新说明);
        return Result.成功(结果);
    }

    @GetMapping("/resources/{id}/versions")
    public Result<List<Map<String, Object>>> 版本历史(@PathVariable Long id) {
        List<Map<String, Object>> 列表 = 资源服务.获取版本历史(id);
        return Result.成功(列表);
    }

    // ========== 分类管理 ==========

    @PostMapping("/categories")
    public Result<Map<String, Object>> 创建分类(@RequestBody Map<String, Object> 请求体) {
        要求教师或管理员();
        Long 用户ID = 获取当前用户ID();
        String 名称 = (String) 请求体.get("名称");
        Long 父级ID = 请求体.get("父级ID") != null ?
                Long.valueOf(请求体.get("父级ID").toString()) : null;
        Integer 排序序号 = 请求体.get("排序序号") != null ?
                Integer.valueOf(请求体.get("排序序号").toString()) : null;
        Map<String, Object> 结果 = 资源服务.创建分类(用户ID, 名称, 父级ID, 排序序号);
        return Result.成功(结果);
    }

    @PutMapping("/categories/{id}")
    public Result<Void> 更新分类(@PathVariable Long id, @RequestBody Map<String, Object> 请求体) {
        要求教师或管理员();
        String 名称 = (String) 请求体.get("名称");
        Long 父级ID = 请求体.get("父级ID") != null ?
                Long.valueOf(请求体.get("父级ID").toString()) : null;
        Integer 排序序号 = 请求体.get("排序序号") != null ?
                Integer.valueOf(请求体.get("排序序号").toString()) : null;
        资源服务.更新分类(id, 名称, 父级ID, 排序序号);
        return Result.成功();
    }

    @DeleteMapping("/categories/{id}")
    public Result<Void> 删除分类(@PathVariable Long id) {
        要求管理员角色();
        资源服务.删除分类(id);
        return Result.成功();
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

    private void 要求教师或管理员() {
        Authentication 认证 = SecurityContextHolder.getContext().getAuthentication();
        boolean 允许 = 认证.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_管理员") ||
                               a.getAuthority().equals("ROLE_教师"));
        if (!允许) {
            throw new com.campus.common.exception.BusinessException(
                    com.campus.common.result.ResultCode.禁止访问);
        }
    }

    private void 要求管理员角色() {
        if (!当前用户是否管理员()) {
            throw new com.campus.common.exception.BusinessException(
                    com.campus.common.result.ResultCode.禁止访问);
        }
    }
}
