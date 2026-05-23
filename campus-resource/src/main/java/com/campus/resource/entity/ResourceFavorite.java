package com.campus.resource.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "收藏表")
public class ResourceFavorite {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "用户ID", nullable = false)
    private Long 用户ID;

    @Column(name = "资源ID", nullable = false)
    private Long 资源ID;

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
    public Long get资源ID() { return 资源ID; }
    public void set资源ID(Long 资源ID) { this.资源ID = 资源ID; }
    public LocalDateTime get创建时间() { return 创建时间; }
    public void set创建时间(LocalDateTime 创建时间) { this.创建时间 = 创建时间; }
}
