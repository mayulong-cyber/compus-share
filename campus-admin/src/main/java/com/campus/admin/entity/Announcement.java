package com.campus.admin.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "公告表")
public class Announcement {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "标题", nullable = false, length = 128)
    private String 标题;

    @Lob
    @Column(name = "内容", columnDefinition = "TEXT")
    private String 内容;

    @Column(name = "是否置顶")
    private Boolean 是否置顶 = false;

    @Column(name = "发布者ID")
    private Long 发布者ID;

    @Column(name = "创建时间")
    private LocalDateTime 创建时间;

    @PrePersist
    public void prePersist() {
        if (this.创建时间 == null) {
            this.创建时间 = LocalDateTime.now();
        }
        if (this.是否置顶 == null) {
            this.是否置顶 = false;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String get标题() { return 标题; }
    public void set标题(String 标题) { this.标题 = 标题; }

    public String get内容() { return 内容; }
    public void set内容(String 内容) { this.内容 = 内容; }

    public Boolean get是否置顶() { return 是否置顶; }
    public void set是否置顶(Boolean 是否置顶) { this.是否置顶 = 是否置顶; }

    public Long get发布者ID() { return 发布者ID; }
    public void set发布者ID(Long 发布者ID) { this.发布者ID = 发布者ID; }

    public LocalDateTime get创建时间() { return 创建时间; }
    public void set创建时间(LocalDateTime 创建时间) { this.创建时间 = 创建时间; }
}
