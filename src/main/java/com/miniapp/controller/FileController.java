package com.miniapp.controller;

import com.miniapp.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/file")
@Tag(name = "文件管理")
public class FileController {

    private static final String UPLOAD_PATH = "/tmp/miniapp-uploads/";

    @PostMapping("/upload")
    @Operation(summary = "文件上传")
    public Result<Map<String, String>> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error(400, "文件不能为空");
        }

        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return Result.error(400, "文件名无效");
        }

        // 获取文件扩展名
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = originalFilename.substring(dotIndex);
        }

        // 生成新文件名
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;
        String relativePath = datePath + "/" + newFilename;
        String fullPath = UPLOAD_PATH + relativePath;

        // 创建目录
        File uploadDir = new File(UPLOAD_PATH, datePath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 保存文件
        try {
            File destFile = new File(fullPath);
            file.transferTo(destFile);

            // 返回文件访问路径
            Map<String, String> data = new HashMap<>();
            data.put("filename", newFilename);
            data.put("originalFilename", originalFilename);
            data.put("path", "/uploads/" + relativePath);
            data.put("size", String.valueOf(file.getSize()));
            data.put("contentType", file.getContentType());

            return Result.success("上传成功", data);
        } catch (IOException e) {
            return Result.error(500, "文件保存失败: " + e.getMessage());
        }
    }
}
