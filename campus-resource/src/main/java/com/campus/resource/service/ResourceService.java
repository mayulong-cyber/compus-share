package com.campus.resource.service;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.common.util.SnowflakeIdGenerator;
import com.campus.resource.entity.Resource;
import com.campus.resource.entity.ResourceCategory;
import com.campus.resource.entity.ResourceVersion;
import com.campus.resource.repository.ResourceCategoryRepository;
import com.campus.resource.repository.ResourceRepository;
import com.campus.resource.repository.ResourceVersionRepository;
import com.campus.user.entity.User;
import com.campus.user.repository.UserRepository;
import com.campus.user.service.PointsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ResourceService {

    private static final Logger log = LoggerFactory.getLogger(ResourceService.class);

    private final ResourceRepository 资源仓储;
    private final ResourceCategoryRepository 分类仓储;
    private final ResourceVersionRepository 版本仓储;
    private final UserRepository 用户仓储;
    private final FileStorageService 文件存储服务;
    private final SearchService 搜索服务;
    private final PointsService 积分服务;
    private final SnowflakeIdGenerator id生成器 = new SnowflakeIdGenerator(2);

    public ResourceService(ResourceRepository 资源仓储,
                           ResourceCategoryRepository 分类仓储,
                           ResourceVersionRepository 版本仓储,
                           UserRepository 用户仓储,
                           FileStorageService 文件存储服务,
                           SearchService 搜索服务,
                           PointsService 积分服务) {
        this.资源仓储 = 资源仓储;
        this.分类仓储 = 分类仓储;
        this.版本仓储 = 版本仓储;
        this.用户仓储 = 用户仓储;
        this.文件存储服务 = 文件存储服务;
        this.搜索服务 = 搜索服务;
        this.积分服务 = 积分服务;
    }

    @Transactional
    public Map<String, Object> 上传资源(MultipartFile 文件, String 标题,
                                       Long 分类ID, String 描述, Long 上传者ID) {
        String 文件相对路径 = 文件存储服务.存储文件(文件);

        Resource 资源 = new Resource();
        资源.setId(id生成器.生成ID());
        资源.set标题(标题);
        资源.set分类ID(分类ID);
        资源.set描述(描述);
        资源.set文件路径(文件相对路径);
        资源.set文件大小(文件.getSize());
        资源.set版本号("1.0");
        资源.set状态("正常");
        资源.set上传者ID(上传者ID);
        资源.set浏览数(0);
        资源.set下载数(0);

        资源仓储.save(资源);
        搜索服务.清除所有搜索缓存();
        积分服务.增加积分(上传者ID, 5, "上传资源");
        log.info("资源上传成功: id={}, 标题={}, 上传者={}", 资源.getId(), 标题, 上传者ID);

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("资源ID", 资源.getId());
        结果.put("标题", 资源.get标题());
        结果.put("文件大小", 资源.get文件大小());
        return 结果;
    }

    public Map<String, Object> 获取资源列表(int 页码, int 每页大小,
                                           Long 分类ID, String 关键词) {
        // 1. 尝试 Redis 缓存
        String 缓存键 = 搜索服务.生成缓存键(关键词, 分类ID, 页码, 每页大小);
        Map<String, Object> 缓存结果 = 搜索服务.获取缓存搜索结果(缓存键);
        if (缓存结果 != null) {
            // 搜索关键词即使命中缓存也记录
            if (关键词 != null && !关键词.isBlank()) {
                搜索服务.记录搜索关键词(关键词.trim());
            }
            return 缓存结果;
        }

        // 2. 缓存未命中 — 查 MySQL
        PageRequest 分页请求 = PageRequest.of(页码 - 1, 每页大小, Sort.by(Sort.Direction.DESC, "创建时间"));
        Page<Resource> 分页结果;
        String 状态 = "正常";

        if (分类ID != null && (关键词 != null && !关键词.isBlank())) {
            分页结果 = 资源仓储.findBy状态And标题ContainingAnd分类ID(状态, 关键词, 分类ID, 分页请求);
        } else if (分类ID != null) {
            分页结果 = 资源仓储.findBy状态And分类ID(状态, 分类ID, 分页请求);
        } else if (关键词 != null && !关键词.isBlank()) {
            分页结果 = 资源仓储.findBy状态And标题Containing(状态, 关键词, 分页请求);
        } else {
            分页结果 = 资源仓储.findBy状态(状态, 分页请求);
        }

        // 3. 批量获取上传者姓名（修复 N+1）
        Map<Long, String> 用户姓名映射 = 批量获取用户姓名(分页结果.getContent());

        List<Map<String, Object>> 资源列表 = 分页结果.getContent().stream()
                .map(r -> 转为摘要映射(r, 用户姓名映射))
                .collect(Collectors.toList());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 分页结果.getTotalElements());
        结果.put("总页数", 分页结果.getTotalPages());
        结果.put("当前页", 页码);
        结果.put("列表", 资源列表);

        // 4. 写入 Redis 缓存
        搜索服务.缓存搜索结果(缓存键, 结果);

        // 5. 记录搜索关键词
        if (关键词 != null && !关键词.isBlank()) {
            搜索服务.记录搜索关键词(关键词.trim());
        }

        return 结果;
    }

    @Transactional
    public Map<String, Object> 获取资源详情(Long 资源ID) {
        Resource 资源 = 资源仓储.findById(资源ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));

        if ("已删除".equals(资源.get状态())) {
            throw new BusinessException(ResultCode.资源不存在);
        }

        资源仓储.increment浏览数(资源ID);
        资源.set浏览数(资源.get浏览数() + 1);

        String 上传者姓名 = 获取上传者姓名(资源.get上传者ID());

        Map<String, Object> 结果 = 转为详情映射(资源);
        结果.put("上传者姓名", 上传者姓名);
        return 结果;
    }

    @Transactional
    public Map<String, Object> 更新资源(Long 资源ID, Long 用户ID,
                                       String 标题, Long 分类ID, String 描述) {
        Resource 资源 = 资源仓储.findById(资源ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));

        if (!资源.get上传者ID().equals(用户ID)) {
            throw new BusinessException(ResultCode.禁止访问);
        }

        if (标题 != null) 资源.set标题(标题);
        if (分类ID != null) 资源.set分类ID(分类ID);
        if (描述 != null) 资源.set描述(描述);

        资源仓储.save(资源);
        搜索服务.清除所有搜索缓存();

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("资源ID", 资源ID);
        结果.put("消息", "更新成功");
        return 结果;
    }

    @Transactional
    public void 删除资源(Long 资源ID, Long 用户ID, boolean 是否管理员) {
        Resource 资源 = 资源仓储.findById(资源ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));

        if (!资源.get上传者ID().equals(用户ID) && !是否管理员) {
            throw new BusinessException(ResultCode.禁止访问);
        }

        资源.set状态("已删除");
        资源仓储.save(资源);
        搜索服务.清除所有搜索缓存();
        log.info("资源已删除: id={}", 资源ID);
    }

    public List<Map<String, Object>> 获取最新资源(int 数量) {
        PageRequest 分页请求 = PageRequest.of(0, 数量, Sort.by(Sort.Direction.DESC, "创建时间"));
        Page<Resource> 分页结果 = 资源仓储.findBy状态OrderBy创建时间Desc("正常", 分页请求);

        Map<Long, String> 用户姓名映射 = 批量获取用户姓名(分页结果.getContent());

        return 分页结果.getContent().stream()
                .map(r -> 转为摘要映射(r, 用户姓名映射))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> 获取分类树() {
        List<ResourceCategory> 所有分类 = 分类仓储.findAllByOrderBy排序序号Asc();

        Map<Long, List<ResourceCategory>> 子分类映射 = 所有分类.stream()
                .filter(c -> c.get父级ID() != null)
                .collect(Collectors.groupingBy(ResourceCategory::get父级ID));

        return 所有分类.stream()
                .filter(c -> c.get父级ID() == null)
                .map(c -> 转为分类节点(c, 子分类映射))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> 获取所有分类() {
        return 分类仓储.findAllByOrderBy排序序号Asc().stream()
                .map(c -> {
                    Map<String, Object> 节点 = new HashMap<>();
                    节点.put("id", c.getId());
                    节点.put("名称", c.get名称());
                    节点.put("父级ID", c.get父级ID());
                    节点.put("排序序号", c.get排序序号());
                    return 节点;
                })
                .collect(Collectors.toList());
    }

    // ========== 分类管理 ==========

    @Transactional
    public Map<String, Object> 创建分类(Long 用户ID, String 名称, Long 父级ID, Integer 排序序号) {
        if (名称 == null || 名称.isBlank()) {
            throw new BusinessException(ResultCode.参数错误);
        }
        ResourceCategory 分类 = new ResourceCategory();
        分类.setId(new SnowflakeIdGenerator(2).生成ID());
        分类.set名称(名称.trim());
        分类.set父级ID(父级ID);
        分类.set排序序号(排序序号 != null ? 排序序号 : 0);
        分类 = 分类仓储.save(分类);
        log.info("分类已创建: id={}, 名称={}", 分类.getId(), 名称);

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("分类ID", 分类.getId());
        结果.put("名称", 分类.get名称());
        结果.put("父级ID", 分类.get父级ID());
        return 结果;
    }

    @Transactional
    public void 更新分类(Long 分类ID, String 名称, Long 父级ID, Integer 排序序号) {
        ResourceCategory 分类 = 分类仓储.findById(分类ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));
        if (名称 != null && !名称.isBlank()) {
            分类.set名称(名称.trim());
        }
        if (父级ID != null) {
            // 防止将分类的父级设为自己
            if (父级ID.equals(分类ID)) {
                throw new BusinessException(ResultCode.参数错误);
            }
            分类.set父级ID(父级ID);
        }
        if (排序序号 != null) {
            分类.set排序序号(排序序号);
        }
        分类仓储.save(分类);
        log.info("分类已更新: id={}", 分类ID);
    }

    @Transactional
    public void 删除分类(Long 分类ID) {
        // 检查是否有子分类
        List<ResourceCategory> 子分类列表 = 分类仓储.findBy父级ID(分类ID);
        if (!子分类列表.isEmpty()) {
            throw new BusinessException(3007, "该分类下存在子分类，无法删除");
        }
        if (!分类仓储.existsById(分类ID)) {
            throw new BusinessException(ResultCode.资源不存在);
        }
        分类仓储.deleteById(分类ID);
        log.info("分类已删除: id={}", 分类ID);
    }

    public Map<String, Object> 准备下载(Long 资源ID) {
        Resource 资源 = 资源仓储.findById(资源ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));

        if ("已删除".equals(资源.get状态())) {
            throw new BusinessException(ResultCode.资源不存在);
        }

        Path 文件路径 = 文件存储服务.获取文件路径(资源.get文件路径());
        String 原始文件名 = 资源.get标题() + 提取扩展名(资源.get文件路径());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("文件路径", 文件路径);
        结果.put("原始文件名", 原始文件名);
        结果.put("资源ID", 资源ID);
        return 结果;
    }

    @Transactional
    public Map<String, Object> 准备下载并增加下载数(Long 资源ID) {
        Resource 资源 = 资源仓储.findById(资源ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));

        if ("已删除".equals(资源.get状态())) {
            throw new BusinessException(ResultCode.资源不存在);
        }

        资源仓储.increment下载数(资源ID);
        积分服务.增加积分(资源.get上传者ID(), 1, "资源被下载");

        Path 文件路径 = 文件存储服务.获取文件路径(资源.get文件路径());
        String 原始文件名 = 资源.get标题() + 提取扩展名(资源.get文件路径());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("文件路径", 文件路径);
        结果.put("原始文件名", 原始文件名);
        结果.put("资源ID", 资源ID);
        return 结果;
    }

    // ========== 版本管理 ==========

    @Transactional
    public Map<String, Object> 上传新版本(Long 资源ID, Long 用户ID, MultipartFile 文件, String 更新说明) {
        Resource 资源 = 资源仓储.findById(资源ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));
        if (!资源.get上传者ID().equals(用户ID)) {
            throw new BusinessException(ResultCode.禁止访问);
        }

        String 文件相对路径 = 文件存储服务.存储文件(文件);

        // 生成新版本号
        long 版本数 = 版本仓储.countBy资源ID(资源ID);
        String 新版本号 = "1." + (版本数 + 1);

        // 保存版本记录
        ResourceVersion 版本 = new ResourceVersion();
        版本.setId(new SnowflakeIdGenerator(2).生成ID());
        版本.set资源ID(资源ID);
        版本.set版本号(新版本号);
        版本.set文件路径(文件相对路径);
        版本.set文件大小(文件.getSize());
        版本.set更新说明(更新说明);
        版本仓储.save(版本);

        // 更新资源的文件路径和版本号
        资源.set文件路径(文件相对路径);
        资源.set文件大小(文件.getSize());
        资源.set版本号(新版本号);
        资源仓储.save(资源);
        搜索服务.清除所有搜索缓存();

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("资源ID", 资源ID);
        结果.put("版本号", 新版本号);
        结果.put("文件大小", 文件.getSize());
        return 结果;
    }

    public List<Map<String, Object>> 获取版本历史(Long 资源ID) {
        List<ResourceVersion> 版本列表 = 版本仓储.findBy资源IDOrderBy创建时间Desc(资源ID);
        return 版本列表.stream()
                .map(v -> {
                    Map<String, Object> 映射 = new HashMap<>();
                    映射.put("版本ID", v.getId());
                    映射.put("版本号", v.get版本号());
                    映射.put("文件大小", v.get文件大小());
                    映射.put("更新说明", v.get更新说明());
                    映射.put("创建时间", v.get创建时间());
                    return 映射;
                })
                .collect(Collectors.toList());
    }

    // ========== 私有辅助方法 ==========

    private Map<Long, String> 批量获取用户姓名(List<Resource> 资源列表) {
        Set<Long> 上传者ID集合 = 资源列表.stream()
                .map(Resource::get上传者ID)
                .collect(Collectors.toSet());
        if (上传者ID集合.isEmpty()) {
            return Map.of();
        }
        return 用户仓储.findAllById(上传者ID集合).stream()
                .collect(Collectors.toMap(User::getId, User::get姓名));
    }

    private String 获取上传者姓名(Long 用户ID) {
        return 用户仓储.findById(用户ID)
                .map(User::get姓名)
                .orElse("未知用户");
    }

    private Map<String, Object> 转为摘要映射(Resource 资源) {
        Map<String, Object> 映射 = new HashMap<>();
        映射.put("id", 资源.getId());
        映射.put("标题", 资源.get标题());
        映射.put("分类ID", 资源.get分类ID());
        映射.put("文件大小", 资源.get文件大小());
        映射.put("上传者ID", 资源.get上传者ID());
        映射.put("上传者姓名", 获取上传者姓名(资源.get上传者ID()));
        映射.put("浏览数", 资源.get浏览数());
        映射.put("下载数", 资源.get下载数());
        映射.put("创建时间", 资源.get创建时间());
        return 映射;
    }

    private Map<String, Object> 转为摘要映射(Resource 资源, Map<Long, String> 用户姓名映射) {
        Map<String, Object> 映射 = new HashMap<>();
        映射.put("id", 资源.getId());
        映射.put("标题", 资源.get标题());
        映射.put("分类ID", 资源.get分类ID());
        映射.put("文件大小", 资源.get文件大小());
        映射.put("上传者ID", 资源.get上传者ID());
        映射.put("上传者姓名", 用户姓名映射.getOrDefault(资源.get上传者ID(), "未知用户"));
        映射.put("浏览数", 资源.get浏览数());
        映射.put("下载数", 资源.get下载数());
        映射.put("创建时间", 资源.get创建时间());
        return 映射;
    }

    private Map<String, Object> 转为详情映射(Resource 资源) {
        Map<String, Object> 映射 = 转为摘要映射(资源);
        映射.put("描述", 资源.get描述());
        映射.put("文件路径", 资源.get文件路径());
        映射.put("版本号", 资源.get版本号());
        映射.put("状态", 资源.get状态());
        映射.put("更新时间", 资源.get更新时间());
        return 映射;
    }

    private Map<String, Object> 转为分类节点(ResourceCategory 分类,
                                             Map<Long, List<ResourceCategory>> 子分类映射) {
        Map<String, Object> 节点 = new HashMap<>();
        节点.put("id", 分类.getId());
        节点.put("名称", 分类.get名称());
        节点.put("排序序号", 分类.get排序序号());

        List<ResourceCategory> 子列表 = 子分类映射.getOrDefault(分类.getId(), List.of());
        if (!子列表.isEmpty()) {
            节点.put("子分类", 子列表.stream()
                    .map(c -> 转为分类节点(c, 子分类映射))
                    .collect(Collectors.toList()));
        } else {
            节点.put("子分类", List.of());
        }
        return 节点;
    }

    private String 提取扩展名(String 文件路径) {
        int dotIndex = 文件路径.lastIndexOf('.');
        if (dotIndex < 0) return "";
        return 文件路径.substring(dotIndex);
    }
}
