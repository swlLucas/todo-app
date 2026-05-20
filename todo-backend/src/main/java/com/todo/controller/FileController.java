package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.exception.BusinessException;
import com.todo.mapper.TaskImageMapper;
import com.todo.security.SecurityUtils;
import com.todo.service.FileStorageService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;
    private final TaskImageMapper taskImageMapper;

    @PostMapping("/upload")
    public ApiResponse<FileStorageService.StoredFile> upload(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(fileStorageService.store(file));
    }

    @PostMapping("/upload-batch")
    public ApiResponse<List<FileStorageService.StoredFile>> uploadBatch(
            @RequestParam("files") List<MultipartFile> files) {
        return ApiResponse.success(fileStorageService.storeAll(files));
    }

    @PostMapping("/presign")
    public ApiResponse<PresignResponse> presign(@RequestBody PresignRequest req) {
        String url = req.getUrl();
        if (url != null && !url.isBlank()) {
            Long userId = SecurityUtils.currentUserId();
            if (taskImageMapper.countOwnedActiveByUrl(url, userId) <= 0) {
                throw new BusinessException(403, "无权访问该文件");
            }
        }
        return ApiResponse.success(new PresignResponse(
                fileStorageService.generatePresignedUrl(url)));
    }

    @Data
    public static class PresignRequest {
        private String url;
    }

    public record PresignResponse(String url) {}
}
