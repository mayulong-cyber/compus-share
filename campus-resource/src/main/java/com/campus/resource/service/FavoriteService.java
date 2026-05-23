package com.campus.resource.service;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.common.util.SnowflakeIdGenerator;
import com.campus.resource.entity.Resource;
import com.campus.resource.entity.ResourceFavorite;
import com.campus.resource.repository.ResourceFavoriteRepository;
import com.campus.resource.repository.ResourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FavoriteService {

    private static final Logger log = LoggerFactory.getLogger(FavoriteService.class);

    private final ResourceFavoriteRepository 收藏仓储;
    private final ResourceRepository 资源仓储;
    private final SnowflakeIdGenerator id生成器 = new SnowflakeIdGenerator(9);

    public FavoriteService(ResourceFavoriteRepository 收藏仓储,
                           ResourceRepository 资源仓储) {
        this.收藏仓储 = 收藏仓储;
        this.资源仓储 = 资源仓储;
    }

    @Transactional
    public Map<String, Object> 收藏资源(Long 用户ID, Long 资源ID) {
        Resource 资源 = 资源仓储.findById(资源ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));
        if ("已删除".equals(资源.get状态())) {
            throw new BusinessException(ResultCode.资源状态异常);
        }
        if (收藏仓储.existsBy用户IDAnd资源ID(用户ID, 资源ID)) {
            throw new BusinessException(ResultCode.收藏已存在);
        }
        ResourceFavorite 收藏 = new ResourceFavorite();
        收藏.setId(id生成器.生成ID());
        收藏.set用户ID(用户ID);
        收藏.set资源ID(资源ID);
        收藏 = 收藏仓储.save(收藏);

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("收藏ID", 收藏.getId());
        结果.put("创建时间", 收藏.get创建时间());
        return 结果;
    }

    @Transactional
    public void 取消收藏(Long 用户ID, Long 资源ID) {
        if (!收藏仓储.existsBy用户IDAnd资源ID(用户ID, 资源ID)) {
            throw new BusinessException(ResultCode.未收藏该资源);
        }
        收藏仓储.deleteBy用户IDAnd资源ID(用户ID, 资源ID);
        log.info("取消收藏: 用户={}, 资源={}", 用户ID, 资源ID);
    }

    public Map<String, Object> 是否已收藏(Long 用户ID, Long 资源ID) {
        Map<String, Object> 结果 = new HashMap<>();
        结果.put("已收藏", 收藏仓储.existsBy用户IDAnd资源ID(用户ID, 资源ID));
        return 结果;
    }

    public Map<String, Object> 获取用户收藏列表(Long 用户ID, int 页码, int 每页大小) {
        PageRequest 分页请求 = PageRequest.of(页码 - 1, 每页大小, Sort.by(Sort.Direction.DESC, "创建时间"));
        Page<ResourceFavorite> 分页结果 = 收藏仓储.findBy用户IDOrderBy创建时间Desc(用户ID, 分页请求);

        Set<Long> 资源IDs = 分页结果.getContent().stream()
                .map(ResourceFavorite::get资源ID)
                .collect(Collectors.toSet());

        Map<Long, Resource> 资源映射 = new HashMap<>();
        if (!资源IDs.isEmpty()) {
            资源仓储.findAllById(资源IDs).forEach(r -> 资源映射.put(r.getId(), r));
        }

        List<Map<String, Object>> 列表 = new ArrayList<>();
        for (ResourceFavorite 收藏 : 分页结果.getContent()) {
            Resource 资源 = 资源映射.get(收藏.get资源ID());
            if (资源 == null) continue;
            Map<String, Object> 项 = new HashMap<>();
            项.put("收藏ID", 收藏.getId());
            项.put("资源ID", 资源.getId());
            项.put("标题", 资源.get标题());
            项.put("文件大小", 资源.get文件大小());
            项.put("下载数", 资源.get下载数());
            项.put("上传者ID", 资源.get上传者ID());
            项.put("收藏时间", 收藏.get创建时间());
            列表.add(项);
        }

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 分页结果.getTotalElements());
        结果.put("总页数", 分页结果.getTotalPages());
        结果.put("当前页", 页码);
        结果.put("列表", 列表);
        return 结果;
    }
}
