package com.campus.social.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "私信表")
public class PrivateMessage {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "发送者ID", nullable = false)
    private Long 发送者ID;

    @Column(name = "接收者ID", nullable = false)
    private Long 接收者ID;

    @Column(name = "内容", length = 2048, nullable = false)
    private String 内容;

    @Column(name = "是否已读")
    private Boolean 是否已读 = false;

    @Column(name = "创建时间")
    private LocalDateTime 创建时间;

    @PrePersist
    public void prePersist() {
        if (this.创建时间 == null) {
            this.创建时间 = LocalDateTime.now();
        }
        if (this.是否已读 == null) {
            this.是否已读 = false;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long get发送者ID() { return 发送者ID; }
    public void set发送者ID(Long 发送者ID) { this.发送者ID = 发送者ID; }

    public Long get接收者ID() { return 接收者ID; }
    public void set接收者ID(Long 接收者ID) { this.接收者ID = 接收者ID; }

    public String get内容() { return 内容; }
    public void set内容(String 内容) { this.内容 = 内容; }

    public Boolean get是否已读() { return 是否已读; }
    public void set是否已读(Boolean 是否已读) { this.是否已读 = 是否已读; }

    public LocalDateTime get创建时间() { return 创建时间; }
    public void set创建时间(LocalDateTime 创建时间) { this.创建时间 = 创建时间; }
}
