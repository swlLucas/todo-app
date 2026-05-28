package com.todo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.todo.dto.ApiResponse;
import com.todo.entity.Anime;
import com.todo.entity.User;
import com.todo.exception.BusinessException;
import com.todo.mapper.AnimeMapper;
import com.todo.mapper.TaskImageMapper;
import com.todo.mapper.UserMapper;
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
    private final AnimeMapper animeMapper;
    private final UserMapper userMapper;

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
            if (!isOwnedUploadedUrl(url, userId)) {
                throw new BusinessException(403, "Forbidden file access");
            }
        }
        return ApiResponse.success(new PresignResponse(
                fileStorageService.generatePresignedUrl(url)));
    }

    private boolean isOwnedUploadedUrl(String url, Long userId) {
        if (taskImageMapper.countOwnedActiveByUrl(url, userId) > 0) {
            return true;
        }
        Long avatarCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getId, userId)
                .eq(User::getAvatarUrl, url));
        if (avatarCount > 0) {
            return true;
        }
        Long animeCoverCount = animeMapper.selectCount(new LambdaQueryWrapper<Anime>()
                .eq(Anime::getUserId, userId)
                .eq(Anime::getCoverUrl, url)
                .eq(Anime::getDeleted, 0));
        return animeCoverCount > 0;
    }

    @Data
    public static class PresignRequest {
        private String url;
    }

    public record PresignResponse(String url) {}
}
