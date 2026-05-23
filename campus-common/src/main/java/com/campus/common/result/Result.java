package com.campus.common.result;

/**
 * 统一响应体，所有接口返回此格式
 */
public class Result<T> {

    private int code;
    private String message;
    private T data;

    private Result() {}

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> 成功(T data) {
        return new Result<>(ResultCode.成功.getCode(), ResultCode.成功.getMessage(), data);
    }

    public static <T> Result<T> 成功() {
        return 成功(null);
    }

    public static <T> Result<T> 失败(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> 失败(ResultCode code) {
        return new Result<>(code.getCode(), code.getMessage(), null);
    }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
