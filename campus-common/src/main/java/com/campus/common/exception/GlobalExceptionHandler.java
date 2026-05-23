package com.campus.common.exception;

import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

/**
 * 全局异常处理器，拦截所有 Controller 抛出的异常并统一返回中文响应
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public Result<Void> 处理业务异常(BusinessException e) {
        log.warn("业务异常：{}", e.getMessage());
        return Result.失败(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> 处理文件过大异常(MaxUploadSizeExceededException e) {
        log.warn("文件大小超限");
        return Result.失败(ResultCode.文件上传失败.getCode(), "文件大小超过上限，请上传小于50MB的文件");
    }

    @ExceptionHandler(MultipartException.class)
    public Result<Void> 处理上传异常(MultipartException e) {
        log.warn("文件上传异常: {}", e.getMessage());
        return Result.失败(ResultCode.文件上传失败);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> 处理未知异常(Exception e) {
        log.error("系统异常", e);
        return Result.失败(ResultCode.服务器错误);
    }
}
