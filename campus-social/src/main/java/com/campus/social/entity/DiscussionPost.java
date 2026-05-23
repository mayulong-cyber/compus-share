package com.campus.social.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "讨论帖表")
public class DiscussionPost {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "版块ID", nullable = false)
    private Long 版块ID;

    @Column(name = "用户ID", nullable = false)
    private Long 用户ID;

    @Column(name = "标题", length = 128, nullable = false)
    private String 标题;

    @Lob
    @Column(name = "内容", columnDefinition = "TEXT", nullable = false)
    private String 内容;

    @Column(name = "是否置顶")
    private Boolean 是否置顶 = false;

    @Column(name = "浏览数")
    private Integer 浏览数 = 0;

    @Column(name = "创建时间")
    private LocalDateTime 创建时间;

    @Column(name = "更新时间")
    private LocalDateTime 更新时间;

    @PrePersist
    public void prePersist() {
        if (this.创建时间 == null) {
            this.创建时间 = LocalDateTime.now();
        }
        if (this.更新时间 == null) {
            this.更新时间 = LocalDateTime.now();
        }
        if (this.是否置顶 == null) {
            this.是否置顶 = false;
        }
        if (this.浏览数 == null) {
            this.浏览数 = 0;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.更新时间 = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long get版块ID() { return 版块ID; }
    public void set版块ID(Long 版块ID) { this.版块ID = 版块ID; }

    public Long get用户ID() { return 用户ID; }
    public void set用户ID(Long 用户ID) { this.用户ID = 用户ID; }

    public String get标题() { return 标题; }
    public void set标题(String 标题) { this.标题 = 标题; }

    public String get内容() { return 内容; }
    public void set内容(String 内容) { this.内容 = 内容; }

    public Boolean get是否置顶() { return 是否置顶; }
    public void set是否置顶(Boolean 是否置顶) { this.是否置顶 = 是否置顶; }

    public Integer get浏览数() { return 浏览数; }
    public void set浏览数(Integer 浏览数) { this.浏览数 = 浏览数; }

    public LocalDateTime get创建时间() { return 创建时间; }
    public void set创建时间(LocalDateTime 创建时间) { this.创建时间 = 创建时间; }

    public LocalDateTime get更新时间() { return 更新时间; }
    public void set更新时间(LocalDateTime 更新时间) { this.更新时间 = 更新时间; }
}
