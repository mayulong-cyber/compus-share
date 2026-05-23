package com.campus.user.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "积分记录表")
public class PointsLog {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "用户ID", nullable = false)
    private Long 用户ID;

    @Column(name = "积分变动", nullable = false)
    private Integer 积分变动;

    @Column(name = "原因", length = 128, nullable = false)
    private String 原因;

    @Column(name = "创建时间")
    private LocalDateTime 创建时间;

    @PrePersist
    public void prePersist() {
        if (this.创建时间 == null) {
            this.创建时间 = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long get用户ID() { return 用户ID; }
    public void set用户ID(Long 用户ID) { this.用户ID = 用户ID; }

    public Integer get积分变动() { return 积分变动; }
    public void set积分变动(Integer 积分变动) { this.积分变动 = 积分变动; }

    public String get原因() { return 原因; }
    public void set原因(String 原因) { this.原因 = 原因; }

    public LocalDateTime get创建时间() { return 创建时间; }
    public void set创建时间(LocalDateTime 创建时间) { this.创建时间 = 创建时间; }
}
