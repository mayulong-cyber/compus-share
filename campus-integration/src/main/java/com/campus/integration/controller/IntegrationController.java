package com.campus.integration.controller;

import com.campus.common.result.Result;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/integration")
public class IntegrationController {

    // ========== 图书馆检索 ==========

    @GetMapping("/library/books")
    public Result<Map<String, Object>> 检索图书(
            @RequestParam(defaultValue = "") String 关键词,
            @RequestParam(defaultValue = "1") int 页码,
            @RequestParam(defaultValue = "10") int 每页大小) {
        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 0);
        结果.put("总页数", 0);
        结果.put("当前页", 页码);
        结果.put("提示", "图书馆系统对接中，暂不可用");
        结果.put("列表", List.of());
        return Result.成功(结果);
    }

    @GetMapping("/library/books/{isbn}")
    public Result<Map<String, Object>> 图书详情(@PathVariable String isbn) {
        Map<String, Object> 结果 = new HashMap<>();
        结果.put("isbn", isbn);
        结果.put("提示", "图书馆系统对接中，暂不可用");
        return Result.成功(结果);
    }

    // ========== 课程信息 ==========

    @GetMapping("/academic/courses")
    public Result<Map<String, Object>> 查询课表(
            @RequestParam(required = false) String 学期,
            @RequestParam(defaultValue = "1") int 页码,
            @RequestParam(defaultValue = "20") int 每页大小) {
        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 0);
        结果.put("总页数", 0);
        结果.put("当前页", 页码);
        结果.put("提示", "教务系统对接中，暂不可用");
        结果.put("列表", List.of());
        return Result.成功(结果);
    }

    @GetMapping("/academic/grades")
    public Result<Map<String, Object>> 查询成绩(
            @RequestParam(required = false) String 学期) {
        Map<String, Object> 结果 = new HashMap<>();
        结果.put("提示", "教务系统对接中，暂不可用");
        结果.put("列表", List.of());
        return Result.成功(结果);
    }

    // ========== 实验室预约 ==========

    @GetMapping("/lab/rooms")
    public Result<Map<String, Object>> 实验室列表() {
        Map<String, Object> 结果 = new HashMap<>();
        结果.put("提示", "实验室系统对接中，暂不可用");
        结果.put("列表", List.of());
        return Result.成功(结果);
    }

    @GetMapping("/lab/rooms/{id}/schedule")
    public Result<Map<String, Object>> 实验室空闲时段(@PathVariable Long id,
                                                   @RequestParam(required = false) String 日期) {
        Map<String, Object> 结果 = new HashMap<>();
        结果.put("实验室ID", id);
        结果.put("日期", 日期);
        结果.put("提示", "实验室系统对接中，暂不可用");
        结果.put("空闲时段", List.of());
        return Result.成功(结果);
    }
}
