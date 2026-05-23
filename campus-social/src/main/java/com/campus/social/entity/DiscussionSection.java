package com.campus.social.entity;

import java.util.*;

public enum DiscussionSection {
    学习交流(1, "学习交流"),
    校园生活(2, "校园生活"),
    资源推荐(3, "资源推荐"),
    技术讨论(4, "技术讨论");

    private final int 版块ID;
    private final String 版块名称;

    DiscussionSection(int 版块ID, String 版块名称) {
        this.版块ID = 版块ID;
        this.版块名称 = 版块名称;
    }

    public int get版块ID() { return 版块ID; }
    public String get版块名称() { return 版块名称; }

    public static DiscussionSection 根据ID(int id) {
        for (DiscussionSection s : values()) {
            if (s.版块ID == id) return s;
        }
        throw new IllegalArgumentException("无效的版块ID: " + id);
    }

    public static List<Map<String, Object>> 获取所有版块() {
        List<Map<String, Object>> 列表 = new ArrayList<>();
        for (DiscussionSection s : values()) {
            Map<String, Object> 项 = new HashMap<>();
            项.put("版块ID", s.版块ID);
            项.put("版块名称", s.版块名称);
            列表.add(项);
        }
        return 列表;
    }
}
