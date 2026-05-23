package com.campus.user.entity;

/**
 * 用户角色枚举
 */
public enum RoleEnum {
    学生("学生"),
    教师("教师"),
    管理员("管理员");

    private final String 角色名称;

    RoleEnum(String 角色名称) {
        this.角色名称 = 角色名称;
    }

    public String get角色名称() {
        return 角色名称;
    }
}
