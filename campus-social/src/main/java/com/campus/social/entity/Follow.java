package com.campus.social.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "关注表", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"关注者ID", "被关注者ID"})
})
public class Follow {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "关注者ID", nullable = false)
    private Long 关注者ID;

    @Column(name = "被关注者ID", nullable = false)
    private Long 被关注者ID;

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

    public Long get关注者ID() { return 关注者ID; }
    public void set关注者ID(Long 关注者ID) { this.关注者ID = 关注者ID; }

    public Long get被关注者ID() { return 被关注者ID; }
    public void set被关注者ID(Long 被关注者ID) { this.被关注者ID = 被关注者ID; }

    public LocalDateTime get创建时间() { return 创建时间; }
    public void set创建时间(LocalDateTime 创建时间) { this.创建时间 = 创建时间; }
}
