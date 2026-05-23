package com.campus.social.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "评论表")
public class Comment {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "资源ID", nullable = false)
    private Long 资源ID;

    @Column(name = "用户ID", nullable = false)
    private Long 用户ID;

    @Column(name = "父级ID")
    private Long 父级ID;

    @Column(name = "内容", length = 1024, nullable = false)
    private String 内容;

    @Column(name = "点赞数")
    private Integer 点赞数 = 0;

    @Column(name = "创建时间")
    private LocalDateTime 创建时间;

    @PrePersist
    public void prePersist() {
        if (this.创建时间 == null) {
            this.创建时间 = LocalDateTime.now();
        }
        if (this.点赞数 == null) {
            this.点赞数 = 0;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long get资源ID() { return 资源ID; }
    public void set资源ID(Long 资源ID) { this.资源ID = 资源ID; }

    public Long get用户ID() { return 用户ID; }
    public void set用户ID(Long 用户ID) { this.用户ID = 用户ID; }

    public Long get父级ID() { return 父级ID; }
    public void set父级ID(Long 父级ID) { this.父级ID = 父级ID; }

    public String get内容() { return 内容; }
    public void set内容(String 内容) { this.内容 = 内容; }

    public Integer get点赞数() { return 点赞数; }
    public void set点赞数(Integer 点赞数) { this.点赞数 = 点赞数; }

    public LocalDateTime get创建时间() { return 创建时间; }
    public void set创建时间(LocalDateTime 创建时间) { this.创建时间 = 创建时间; }
}
