package com.campus.common.result;

/**
 * 统一响应状态码枚举
 */
public enum ResultCode {

    成功(200, "操作成功"),
    未授权(401, "请先登录"),
    禁止访问(403, "权限不足"),
    资源不存在(404, "资源不存在"),
    参数错误(400, "请求参数有误"),
    服务器错误(500, "服务器繁忙，请稍后重试"),
    账号已停用(1001, "该账号已被停用"),
    账号或密码错误(1002, "学号/工号或密码错误"),
    文件上传失败(2001, "文件上传失败"),
    文件类型不支持(2002, "不支持的文件类型"),
    评论不存在(3001, "评论不存在"),
    关注已存在(3002, "已关注该用户"),
    未关注该用户(3003, "未关注该用户"),
    不能关注自己(3004, "不能关注自己"),
    帖子不存在(3005, "讨论帖不存在"),
    私信发送失败(3006, "私信发送失败"),
    内容不能为空(3007, "内容不能为空"),
    收藏已存在(3008, "已收藏该资源"),
    未收藏该资源(3009, "未收藏该资源"),
    资源状态异常(3010, "资源状态异常，无法操作");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
