package com.campus.resource.service;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.resource.config.FileUploadConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);
    private static final Set<String> 允许的类型 = Set.of(
        "pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx",
        "txt", "zip", "rar", "jpg", "jpeg", "png", "gif"
    );

    private final Path 上传根目录;

    public FileStorageService(FileUploadConfig 配置) {
        this.上传根目录 = Paths.get(配置.get路径()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.上传根目录);
        } catch (IOException e) {
            throw new RuntimeException("无法创建上传根目录: " + this.上传根目录, e);
        }
    }

    public String 存储文件(MultipartFile 文件) {
        if (文件 == null || 文件.isEmpty()) {
            throw new BusinessException(ResultCode.参数错误);
        }
        验证文件类型(文件);

        String 日期路径 = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String 扩展名 = 提取扩展名(文件.getOriginalFilename());
        String 文件名 = UUID.randomUUID().toString() + "." + 扩展名;

        Path 目标目录 = 上传根目录.resolve(日期路径);
        Path 目标路径 = 目标目录.resolve(文件名);

        try {
            Files.createDirectories(目标目录);
            文件.transferTo(目标路径.toFile());
            log.info("文件已存储: {}", 目标路径);
        } catch (IOException e) {
            log.error("文件存储失败", e);
            throw new BusinessException(ResultCode.文件上传失败);
        }

        return 日期路径 + "/" + 文件名;
    }

    public Path 获取文件路径(String 相对路径) {
        Path 完整路径 = 上传根目录.resolve(相对路径).normalize();
        if (!完整路径.startsWith(上传根目录)) {
            throw new BusinessException(ResultCode.资源不存在);
        }
        if (!Files.exists(完整路径)) {
            throw new BusinessException(ResultCode.资源不存在);
        }
        return 完整路径;
    }

    private void 验证文件类型(MultipartFile 文件) {
        String 原始文件名 = 文件.getOriginalFilename();
        if (!StringUtils.hasText(原始文件名)) {
            throw new BusinessException(ResultCode.文件类型不支持);
        }
        String 扩展名 = 提取扩展名(原始文件名).toLowerCase();
        if (!允许的类型.contains(扩展名)) {
            throw new BusinessException(ResultCode.文件类型不支持);
        }
    }

    private String 提取扩展名(String 文件名) {
        int dotIndex = 文件名.lastIndexOf('.');
        if (dotIndex < 0) return "";
        return 文件名.substring(dotIndex + 1);
    }
}
