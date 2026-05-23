package com.campus;

import com.campus.common.util.SnowflakeIdGenerator;
import com.campus.resource.entity.ResourceCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.math.BigInteger;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @PersistenceContext
    private EntityManager 实体管理器;

    @Override
    @Transactional
    public void run(String... args) {
        初始化默认分类();
    }

    private void 初始化默认分类() {
        BigInteger count = (BigInteger) 实体管理器.createNativeQuery(
                "SELECT COUNT(*) FROM 分类表").getSingleResult();
        if (count.intValue() > 0) {
            return;
        }

        log.info("分类表为空，正在写入默认分类数据...");
        SnowflakeIdGenerator idg = new SnowflakeIdGenerator(0);

        // 一级分类
        ResourceCategory 课程资料 = 创建分类(idg.生成ID(), "课程资料", null, 1);
        ResourceCategory 考试真题 = 创建分类(idg.生成ID(), "考试真题", null, 2);
        ResourceCategory 实验报告 = 创建分类(idg.生成ID(), "实验报告", null, 3);
        ResourceCategory 软件工具 = 创建分类(idg.生成ID(), "软件工具", null, 4);

        // 二级分类
        创建分类(idg.生成ID(), "课件讲义", 课程资料.getId(), 1);
        创建分类(idg.生成ID(), "习题答案", 课程资料.getId(), 2);
        创建分类(idg.生成ID(), "期末试卷", 考试真题.getId(), 1);
        创建分类(idg.生成ID(), "期中试卷", 考试真题.getId(), 2);
        创建分类(idg.生成ID(), "物理实验", 实验报告.getId(), 1);
        创建分类(idg.生成ID(), "化学实验", 实验报告.getId(), 2);
        创建分类(idg.生成ID(), "开发工具", 软件工具.getId(), 1);
        创建分类(idg.生成ID(), "设计软件", 软件工具.getId(), 2);

        log.info("默认分类数据写入完成，共 12 条");
    }

    private ResourceCategory 创建分类(Long id, String 名称, Long 父级ID, int 排序) {
        ResourceCategory c = new ResourceCategory();
        c.setId(id);
        c.set名称(名称);
        c.set父级ID(父级ID);
        c.set排序序号(排序);
        实体管理器.persist(c);
        return c;
    }
}
