package com.campus.resource.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "资源版本表")
public class ResourceVersion {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "资源ID", nullable = false)
    private Long 资源ID;

    @Column(name = "版本号", nullable = false, length = 16)
    private String 版本号;

    @Column(name = "文件路径", nullable = false, length = 512)
    private String 文件路径;

    @Column(name = "文件大小", nullable = false)
    private Long 文件大小;

    @Column(name = "更新说明", length = 512)
    private String 更新说明;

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
    public Long get资源ID() { return 资源ID; }
    public void set资源ID(Long 资源ID) { this.资源ID = 资源ID; }
    public String get版本号() { return 版本号; }
    public void set版本号(String 版本号) { this.版本号 = 版本号; }
    public String get文件路径() { return 文件路径; }
    public void set文件路径(String 文件路径) { this.文件路径 = 文件路径; }
    public Long get文件大小() { return 文件大小; }
    public void set文件大小(Long 文件大小) { this.文件大小 = 文件大小; }
    public String get更新说明() { return 更新说明; }
    public void set更新说明(String 更新说明) { this.更新说明 = 更新说明; }
    public LocalDateTime get创建时间() { return 创建时间; }
    public void set创建时间(LocalDateTime 创建时间) { this.创建时间 = 创建时间; }
}
