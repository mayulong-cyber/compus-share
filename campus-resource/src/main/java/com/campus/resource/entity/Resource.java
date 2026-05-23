package com.campus.resource.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 资源实体 — 对应数据库「资源表」（骨架阶段仅定义字段）
 */
@Entity
@Table(name = "资源表")
public class Resource {

    @Id
    private Long id;

    /** 资源标题 */
    @Column(nullable = false, length = 128)
    private String 标题;

    /** 所属分类 ID */
    @Column(nullable = false)
    private Long 分类ID;

    /** 资源描述 */
    @Column(length = 1024)
    private String 描述;

    /** 文件存储路径 */
    @Column(nullable = false, length = 512)
    private String 文件路径;

    /** 文件大小（字节） */
    @Column(nullable = false)
    private Long 文件大小;

    /** 当前版本号 */
    @Column(nullable = false)
    private String 版本号 = "1.0";

    /** 状态：正常、下架、审核中 */
    @Column(nullable = false, length = 16)
    private String 状态 = "正常";

    /** 上传者 ID */
    @Column(nullable = false)
    private Long 上传者ID;

    /** 浏览数 */
    @Column(nullable = false)
    private Integer 浏览数 = 0;

    /** 下载数 */
    @Column(nullable = false)
    private Integer 下载数 = 0;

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

    // Getter / Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String get标题() { return 标题; }
    public void set标题(String 标题) { this.标题 = 标题; }
    public Long get分类ID() { return 分类ID; }
    public void set分类ID(Long 分类ID) { this.分类ID = 分类ID; }
    public String get描述() { return 描述; }
    public void set描述(String 描述) { this.描述 = 描述; }
    public String get文件路径() { return 文件路径; }
    public void set文件路径(String 文件路径) { this.文件路径 = 文件路径; }
    public Long get文件大小() { return 文件大小; }
    public void set文件大小(Long 文件大小) { this.文件大小 = 文件大小; }
    public String get版本号() { return 版本号; }
    public void set版本号(String 版本号) { this.版本号 = 版本号; }
    public String get状态() { return 状态; }
    public void set状态(String 状态) { this.状态 = 状态; }
    public Long get上传者ID() { return 上传者ID; }
    public void set上传者ID(Long 上传者ID) { this.上传者ID = 上传者ID; }
    public Integer get浏览数() { return 浏览数; }
    public void set浏览数(Integer 浏览数) { this.浏览数 = 浏览数; }
    public Integer get下载数() { return 下载数; }
    public void set下载数(Integer 下载数) { this.下载数 = 下载数; }
    public LocalDateTime get创建时间() { return 创建时间; }
    public LocalDateTime get更新时间() { return 更新时间; }
}
