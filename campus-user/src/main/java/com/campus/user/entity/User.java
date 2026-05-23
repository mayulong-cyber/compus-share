package com.campus.user.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户实体 — 对应数据库「用户表」
 */
@Entity
@Table(name = "用户表")
public class User {

    @Id
    private Long id;

    /** 学号或工号，用于登录 */
    @Column(nullable = false, unique = true, length = 32)
    private String 学号或工号;

    /** 密码，BCrypt 加密存储 */
    @Column(nullable = false, length = 128)
    private String 密码;

    /** 真实姓名 */
    @Column(nullable = false, length = 32)
    private String 姓名;

    /** 角色：学生、教师、管理员 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private RoleEnum 角色;

    /** 积分，用于等级计算 */
    @Column(nullable = false)
    private Integer 积分 = 0;

    /** 等级，由积分自动计算 */
    @Column(nullable = false)
    private Integer 等级 = 1;

    /** 头像地址 */
    @Column(length = 256)
    private String 头像;

    /** 账号状态：启用、停用 */
    @Column(nullable = false, length = 8)
    private String 状态 = "启用";

    @Column(nullable = false)
    private LocalDateTime 创建时间;

    @Column(nullable = false)
    private LocalDateTime 更新时间;

    @PrePersist
    protected void 创建前() {
        创建时间 = LocalDateTime.now();
        更新时间 = LocalDateTime.now();
    }

    @PreUpdate
    protected void 更新前() {
        更新时间 = LocalDateTime.now();
    }

    // ========== Getter / Setter ==========

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String get学号或工号() { return 学号或工号; }
    public void set学号或工号(String 学号或工号) { this.学号或工号 = 学号或工号; }
    public String get密码() { return 密码; }
    public void set密码(String 密码) { this.密码 = 密码; }
    public String get姓名() { return 姓名; }
    public void set姓名(String 姓名) { this.姓名 = 姓名; }
    public RoleEnum get角色() { return 角色; }
    public void set角色(RoleEnum 角色) { this.角色 = 角色; }
    public Integer get积分() { return 积分; }
    public void set积分(Integer 积分) { this.积分 = 积分; }
    public Integer get等级() { return 等级; }
    public void set等级(Integer 等级) { this.等级 = 等级; }
    public String get头像() { return 头像; }
    public void set头像(String 头像) { this.头像 = 头像; }
    public String get状态() { return 状态; }
    public void set状态(String 状态) { this.状态 = 状态; }
    public LocalDateTime get创建时间() { return 创建时间; }
    public LocalDateTime get更新时间() { return 更新时间; }
}
