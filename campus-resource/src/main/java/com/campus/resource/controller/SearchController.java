package com.campus.resource.controller;

import com.campus.common.result.Result;
import com.campus.resource.service.ResourceService;
import com.campus.resource.service.SearchService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SearchController {

    private final ResourceService 资源服务;
    private final SearchService 搜索服务;

    public SearchController(ResourceService 资源服务, SearchService 搜索服务) {
        this.资源服务 = 资源服务;
        this.搜索服务 = 搜索服务;
    }

    @GetMapping("/search/hot")
    public Result<List<Map<String, Object>>> 热门搜索() {
        List<Map<String, Object>> 热门列表 = 搜索服务.获取热门搜索(10);
        return Result.成功(热门列表);
    }

    @GetMapping("/search/suggest")
    public Result<List<String>> 搜索建议(@RequestParam("关键词") String 关键词) {
        if (关键词 == null || 关键词.isBlank()) {
            return Result.成功(List.of());
        }
        List<String> 建议列表 = 搜索服务.获取搜索建议(关键词.trim());
        return Result.成功(建议列表);
    }

    @GetMapping("/home")
    public Result<Map<String, Object>> 首页数据() {
        List<Map<String, Object>> 最新资源 = 资源服务.获取最新资源(8);
        List<Map<String, Object>> 热门搜索 = 搜索服务.获取热门搜索(10);

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("最新资源", 最新资源);
        结果.put("热门搜索", 热门搜索);
        return Result.成功(结果);
    }
}
