package com.todo.controller;

import com.todo.dto.ApiResponse;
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
        return ApiResponse.success(new PresignResponse(
                fileStorageService.generatePresignedUrl(req.getUrl())));
    }

    @Data
    public static class PresignRequest {
        private String url;
    }

    public record PresignResponse(String url) {}
}
