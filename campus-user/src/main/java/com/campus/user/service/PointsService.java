package com.campus.user.service;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.common.util.SnowflakeIdGenerator;
import com.campus.user.entity.PointsLog;
import com.campus.user.entity.User;
import com.campus.user.repository.PointsLogRepository;
import com.campus.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PointsService {

    private static final Logger log = LoggerFactory.getLogger(PointsService.class);

    private static final int[] 等级阈值 = {0, 10, 50, 150, 500, 1500};

    private final PointsLogRepository 积分日志仓储;
    private final UserRepository 用户仓储;
    private final EntityManager 实体管理器;
    private final SnowflakeIdGenerator id生成器 = new SnowflakeIdGenerator(7);

    public PointsService(PointsLogRepository 积分日志仓储, UserRepository 用户仓储, EntityManager 实体管理器) {
        this.积分日志仓储 = 积分日志仓储;
        this.用户仓储 = 用户仓储;
        this.实体管理器 = 实体管理器;
    }

    @Transactional
    public void 增加积分(Long 用户ID, int 积分变动, String 原因) {
        PointsLog 记录 = new PointsLog();
        记录.setId(id生成器.生成ID());
        记录.set用户ID(用户ID);
        记录.set积分变动(积分变动);
        记录.set原因(原因);
        积分日志仓储.save(记录);

        // Flush pending inserts BEFORE the JPQL update to avoid losing them
        实体管理器.flush();

        用户仓储.increment积分(用户ID, 积分变动);

        // Re-read user to get updated 积分 for level calc
        User 用户 = 用户仓储.findById(用户ID)
                .orElseThrow(() -> new BusinessException(ResultCode.资源不存在));
        int 新等级 = 计算等级(用户.get积分());
        用户仓储.update等级(用户ID, 新等级);

        log.info("积分变动: 用户={}, 变动={}, 原因={}", 用户ID, 积分变动, 原因);
    }

    public Map<String, Object> 获取积分记录(Long 用户ID, int 页码, int 每页大小) {
        PageRequest 分页请求 = PageRequest.of(页码 - 1, 每页大小);
        Page<PointsLog> 分页结果 = 积分日志仓储.findBy用户IDOrderBy创建时间Desc(用户ID, 分页请求);

        List<Map<String, Object>> 列表 = 分页结果.getContent().stream()
                .map(记录 -> {
                    Map<String, Object> 映射 = new HashMap<>();
                    映射.put("id", 记录.getId());
                    映射.put("积分变动", 记录.get积分变动());
                    映射.put("原因", 记录.get原因());
                    映射.put("创建时间", 记录.get创建时间());
                    return 映射;
                })
                .collect(Collectors.toList());

        Map<String, Object> 结果 = new HashMap<>();
        结果.put("总数", 分页结果.getTotalElements());
        结果.put("总页数", 分页结果.getTotalPages());
        结果.put("当前页", 页码);
        结果.put("列表", 列表);
        return 结果;
    }

    public int 计算等级(int 积分) {
        for (int i = 等级阈值.length - 1; i >= 0; i--) {
            if (积分 >= 等级阈值[i]) {
                return i + 1;
            }
        }
        return 1;
    }

    public Map<String, Object> 获取用户贡献统计(Long 用户ID) {
        Map<String, Object> 统计 = new HashMap<>();
        统计.put("上传数", 积分日志仓储.countBy用户IDAnd原因(用户ID, "上传资源"));
        统计.put("下载数", 积分日志仓储.countBy用户IDAnd原因(用户ID, "资源被下载"));
        统计.put("获赞数", 0);
        return 统计;
    }
}
