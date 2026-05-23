-- ============================================
-- 校内资源分享平台 — 数据库初始化脚本
-- 适用：MySQL 5.7
-- ============================================

-- 创建数据库（如不存在）
CREATE DATABASE IF NOT EXISTS `campus_share`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `campus_share`;

-- ==================== 用户表 ====================
CREATE TABLE IF NOT EXISTS `用户表` (
    `id` BIGINT NOT NULL COMMENT '雪花算法生成的主键',
    `学号或工号` VARCHAR(32) NOT NULL COMMENT '学号（学生）或工号（教师），用于登录',
    `密码` VARCHAR(128) NOT NULL COMMENT 'BCrypt 加密存储',
    `姓名` VARCHAR(32) NOT NULL COMMENT '真实姓名',
    `角色` VARCHAR(16) NOT NULL COMMENT '学生、教师、管理员',
    `积分` INT NOT NULL DEFAULT 0 COMMENT '用户积分',
    `等级` INT NOT NULL DEFAULT 1 COMMENT '用户等级（1-6），由积分自动计算',
    `头像` VARCHAR(256) DEFAULT NULL COMMENT '头像图片地址',
    `状态` VARCHAR(8) NOT NULL DEFAULT '启用' COMMENT '启用 / 停用',
    `创建时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `更新时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_学号或工号` (`学号或工号`),
    KEY `idx_角色` (`角色`),
    KEY `idx_状态` (`状态`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ==================== 分类表 ====================
CREATE TABLE IF NOT EXISTS `分类表` (
    `id` BIGINT NOT NULL,
    `名称` VARCHAR(64) NOT NULL COMMENT '分类名称',
    `父级ID` BIGINT DEFAULT NULL COMMENT '父级分类 ID',
    `排序序号` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    PRIMARY KEY (`id`),
    KEY `idx_父级ID` (`父级ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源分类表';

-- 初始分类数据
INSERT IGNORE INTO `分类表` (`id`, `名称`, `父级ID`, `排序序号`) VALUES
(1001, '课程资料', NULL, 1),
(1002, '考试真题', NULL, 2),
(1003, '实验报告', NULL, 3),
(1004, '软件工具', NULL, 4),
(1005, '课件讲义', 1001, 1),
(1006, '习题答案', 1001, 2),
(1007, '期末试卷', 1002, 1),
(1008, '期中试卷', 1002, 2),
(1009, '物理实验', 1003, 1),
(1010, '化学实验', 1003, 2),
(1011, '开发工具', 1004, 1),
(1012, '设计软件', 1004, 2);

-- ==================== 资源表 ====================
CREATE TABLE IF NOT EXISTS `资源表` (
    `id` BIGINT NOT NULL,
    `标题` VARCHAR(128) NOT NULL COMMENT '资源标题',
    `分类ID` BIGINT NOT NULL COMMENT '所属分类',
    `描述` VARCHAR(1024) DEFAULT NULL COMMENT '资源描述',
    `文件路径` VARCHAR(512) NOT NULL COMMENT '文件存储路径',
    `文件大小` BIGINT NOT NULL COMMENT '文件大小（字节）',
    `版本号` VARCHAR(16) NOT NULL DEFAULT '1.0' COMMENT '当前版本号',
    `状态` VARCHAR(16) NOT NULL DEFAULT '正常' COMMENT '正常、下架、审核中',
    `上传者ID` BIGINT NOT NULL COMMENT '上传者用户 ID',
    `浏览数` INT NOT NULL DEFAULT 0,
    `下载数` INT NOT NULL DEFAULT 0,
    `创建时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `更新时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_分类ID` (`分类ID`),
    KEY `idx_上传者ID` (`上传者ID`),
    KEY `idx_状态` (`状态`),
    KEY `idx_创建时间` (`创建时间`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源表';

-- ==================== 资源版本表 ====================
CREATE TABLE IF NOT EXISTS `资源版本表` (
    `id` BIGINT NOT NULL,
    `资源ID` BIGINT NOT NULL COMMENT '关联资源 ID',
    `版本号` VARCHAR(16) NOT NULL COMMENT '版本号',
    `文件路径` VARCHAR(512) NOT NULL COMMENT '该版本文件路径',
    `文件大小` BIGINT NOT NULL COMMENT '文件大小',
    `更新说明` VARCHAR(512) DEFAULT NULL COMMENT '版本更新说明',
    `创建时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_资源ID` (`资源ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源版本表';

-- ==================== 评论表 ====================
CREATE TABLE IF NOT EXISTS `评论表` (
    `id` BIGINT NOT NULL,
    `资源ID` BIGINT NOT NULL COMMENT '被评论的资源',
    `用户ID` BIGINT NOT NULL COMMENT '评论者',
    `父级ID` BIGINT DEFAULT NULL COMMENT '父评论 ID，支持嵌套回复',
    `内容` VARCHAR(1024) NOT NULL COMMENT '评论内容',
    `点赞数` INT NOT NULL DEFAULT 0,
    `创建时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_资源ID` (`资源ID`),
    KEY `idx_用户ID` (`用户ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- ==================== 关注表 ====================
CREATE TABLE IF NOT EXISTS `关注表` (
    `id` BIGINT NOT NULL,
    `关注者ID` BIGINT NOT NULL COMMENT '主动关注的用户',
    `被关注者ID` BIGINT NOT NULL COMMENT '被关注的用户',
    `创建时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_关注` (`关注者ID`, `被关注者ID`),
    KEY `idx_被关注者` (`被关注者ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='关注关系表';

-- ==================== 私信表 ====================
CREATE TABLE IF NOT EXISTS `私信表` (
    `id` BIGINT NOT NULL,
    `发送者ID` BIGINT NOT NULL,
    `接收者ID` BIGINT NOT NULL,
    `内容` VARCHAR(2048) NOT NULL COMMENT '消息内容',
    `是否已读` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '0 未读 / 1 已读',
    `创建时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_发送者` (`发送者ID`),
    KEY `idx_接收者` (`接收者ID`),
    KEY `idx_会话` (`发送者ID`, `接收者ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私信表';

-- ==================== 讨论帖表 ====================
CREATE TABLE IF NOT EXISTS `讨论帖表` (
    `id` BIGINT NOT NULL,
    `版块ID` BIGINT NOT NULL COMMENT '所属讨论版块',
    `用户ID` BIGINT NOT NULL COMMENT '发帖人',
    `标题` VARCHAR(128) NOT NULL,
    `内容` TEXT NOT NULL COMMENT '正文（支持 Markdown）',
    `是否置顶` TINYINT(1) NOT NULL DEFAULT 0,
    `浏览数` INT NOT NULL DEFAULT 0,
    `创建时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `更新时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_版块ID` (`版块ID`),
    KEY `idx_用户ID` (`用户ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论帖表';

-- ==================== 积分记录表 ====================
CREATE TABLE IF NOT EXISTS `积分记录表` (
    `id` BIGINT NOT NULL,
    `用户ID` BIGINT NOT NULL,
    `积分变动` INT NOT NULL COMMENT '正数为获得，负数为消耗',
    `原因` VARCHAR(128) NOT NULL COMMENT '积分变动原因',
    `创建时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_用户ID` (`用户ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- ==================== 公告表 ====================
CREATE TABLE IF NOT EXISTS `公告表` (
    `id` BIGINT NOT NULL,
    `标题` VARCHAR(128) NOT NULL,
    `内容` TEXT NOT NULL COMMENT '公告正文（富文本）',
    `是否置顶` TINYINT(1) NOT NULL DEFAULT 0,
    `发布者ID` BIGINT NOT NULL COMMENT '管理员 ID',
    `创建时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_发布者` (`发布者ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ==================== 收藏表 ====================
CREATE TABLE IF NOT EXISTS `收藏表` (
    `id` BIGINT NOT NULL COMMENT '收藏记录 ID',
    `用户ID` BIGINT NOT NULL COMMENT '收藏用户 ID',
    `资源ID` BIGINT NOT NULL COMMENT '被收藏资源 ID',
    `创建时间` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_收藏` (`用户ID`, `资源ID`),
    KEY `idx_用户ID` (`用户ID`),
    KEY `idx_资源ID` (`资源ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';
