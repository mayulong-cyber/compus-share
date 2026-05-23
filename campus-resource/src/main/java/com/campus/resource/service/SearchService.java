package com.campus.resource.service;

import com.campus.resource.repository.ResourceRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class SearchService {

    private static final Logger log = LoggerFactory.getLogger(SearchService.class);
    private static final String 搜索缓存前缀 = "search:cache:";
    private static final String 热门搜索键 = "hot:search:keywords";
    private static final long 缓存过期秒数 = 300;

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final ResourceRepository 资源仓储;

    public SearchService(RedisTemplate<String, String> redisTemplate,
                         ObjectMapper objectMapper,
                         ResourceRepository 资源仓储) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.资源仓储 = 资源仓储;
    }

    public String 生成缓存键(String 关键词, Long 分类ID, int 页码, int 每页大小) {
        String 归一化关键词 = (关键词 == null || 关键词.isBlank()) ? "_all_" : 关键词.trim();
        String 归一化分类 = 分类ID == null ? "0" : 分类ID.toString();
        return 搜索缓存前缀 + 归一化关键词 + ":" + 归一化分类 + ":" + 页码 + ":" + 每页大小;
    }

    public void 缓存搜索结果(String 缓存键, Map<String, Object> 结果) {
        try {
            String json = objectMapper.writeValueAsString(结果);
            redisTemplate.opsForValue().set(缓存键, json, 缓存过期秒数, TimeUnit.SECONDS);
            log.debug("搜索缓存已写入: {}", 缓存键);
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis 连接失败，跳过缓存写入");
        } catch (Exception e) {
            log.warn("缓存写入失败: {}", e.getMessage());
        }
    }

    public Map<String, Object> 获取缓存搜索结果(String 缓存键) {
        try {
            String json = redisTemplate.opsForValue().get(缓存键);
            if (json == null) {
                return null;
            }
            log.debug("搜索缓存命中: {}", 缓存键);
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis 连接失败，跳过缓存读取");
            return null;
        } catch (Exception e) {
            log.warn("缓存读取失败: {}", e.getMessage());
            return null;
        }
    }

    public void 清除所有搜索缓存() {
        try {
            Set<String> keys = redisTemplate.keys(搜索缓存前缀 + "*");
            if (keys != null && !keys.isEmpty()) {
                Long 删除数 = redisTemplate.delete(keys);
                log.info("搜索缓存已清除: {} 条", 删除数);
            }
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis 连接失败，跳过缓存清除");
        } catch (Exception e) {
            log.warn("缓存清除失败: {}", e.getMessage());
        }
    }

    public void 记录搜索关键词(String 关键词) {
        if (关键词 == null || 关键词.isBlank()) {
            return;
        }
        try {
            redisTemplate.opsForZSet().incrementScore(热门搜索键, 关键词.trim(), 1);
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis 连接失败，跳过关键词记录");
        } catch (Exception e) {
            log.warn("关键词记录失败: {}", e.getMessage());
        }
    }

    public List<Map<String, Object>> 获取热门搜索(int 数量) {
        try {
            Set<ZSetOperations.TypedTuple<String>> 结果 =
                    redisTemplate.opsForZSet().reverseRangeWithScores(热门搜索键, 0, 数量 - 1);
            if (结果 == null || 结果.isEmpty()) {
                return List.of();
            }
            return 结果.stream()
                    .map(t -> {
                        Map<String, Object> 项 = new HashMap<>();
                        项.put("关键词", t.getValue());
                        项.put("搜索次数", t.getScore() != null ? t.getScore().longValue() : 0L);
                        return 项;
                    })
                    .collect(Collectors.toList());
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis 连接失败，无法获取热门搜索");
            return List.of();
        } catch (Exception e) {
            log.warn("获取热门搜索失败: {}", e.getMessage());
            return List.of();
        }
    }

    public List<String> 获取搜索建议(String 前缀) {
        if (前缀 == null || 前缀.isBlank()) {
            return List.of();
        }
        try {
            return 资源仓储.findDistinct标题By前缀And状态(前缀.trim(), "正常", PageRequest.of(0, 5));
        } catch (Exception e) {
            log.warn("获取搜索建议失败: {}", e.getMessage());
            return List.of();
        }
    }
}
