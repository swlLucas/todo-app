package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.service.FileStorageService;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    /** 上传单文件 */
    @PostMapping("/upload")
    public ApiResponse<FileStorageService.StoredFile> upload(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(fileStorageService.store(file));
    }

    /** 批量上传 */
    @PostMapping("/upload-batch")
    public ApiResponse<List<FileStorageService.StoredFile>> uploadBatch(
            @RequestParam("files") List<MultipartFile> files) {
        return ApiResponse.success(fileStorageService.storeAll(files));
    }

    /**
     * 获取预签名访问 URL（私有空间使用）
     * 前端传入 storedUrl，换取有时效的临时访问地址
     */
    @Hidden
    @PostMapping("/presign")
    public ApiResponse<Map<String, String>> presign(@RequestBody Map<String, String> body) {
        String storedUrl = body.get("url");
        String presignedUrl = fileStorageService.generatePresignedUrl(storedUrl);
        return ApiResponse.success(Map.of("url", presignedUrl));
    }
}
