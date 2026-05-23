package com.campus.resource.entity;

import javax.persistence.*;

/**
 * 资源分类实体 — 对应数据库「分类表」
 */
@Entity
@Table(name = "分类表")
public class ResourceCategory {

    @Id
    private Long id;

    /** 分类名称 */
    @Column(nullable = false, length = 64)
    private String 名称;

    /** 父级分类 ID，为空表示一级分类 */
    private Long 父级ID;

    /** 排序序号 */
    @Column(nullable = false)
    private Integer 排序序号 = 0;

    // Getter / Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String get名称() { return 名称; }
    public void set名称(String 名称) { this.名称 = 名称; }
    public Long get父级ID() { return 父级ID; }
    public void set父级ID(Long 父级ID) { this.父级ID = 父级ID; }
    public Integer get排序序号() { return 排序序号; }
    public void set排序序号(Integer 排序序号) { this.排序序号 = 排序序号; }
}
