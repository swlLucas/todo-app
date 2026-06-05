package com.todo.service;

import com.qiniu.http.Response;
import com.qiniu.storage.BucketManager;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import com.todo.config.OssConfig;
import com.todo.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final OssConfig oss;

    private final UploadManager uploadManager =
            new UploadManager(Configuration.create(Region.autoRegion()));

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp"
    );
    private static final long MAX_SIZE = 10 * 1024 * 1024L;

    // -------- 上传 --------

    public StoredFile store(MultipartFile file) {
        validate(file);
        String ext     = getExt(file.getOriginalFilename());
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String key     = trimSlash(oss.getPrefix()) + "/" + dateDir + "/"
                         + UUID.randomUUID().toString().replace("-", "") + ext;
        try {
            byte[] bytes = file.getInputStream().readAllBytes();
            String mime  = file.getContentType() != null ? file.getContentType() : "image/png";
            Auth auth    = Auth.create(oss.getAccessKey(), oss.getSecretKey());
            String token = auth.uploadToken(oss.getBucket(), key);
            Response resp = uploadManager.put(bytes, key, token, null, mime, false);
            if (!resp.isOK()) {
                throw new BusinessException("七牛上传失败：" + resp.bodyString());
            }
            log.info("OSS upload success, key={}", key);
            return new StoredFile(publicUrl(key), file.getOriginalFilename(), file.getSize());
        } catch (BusinessException e) {
            throw e;
        } catch (IOException e) {
            log.error("OSS upload IO failed", e);
            throw new BusinessException("文件上传失败，请稍后重试");
        } catch (Exception e) {
            log.error("OSS upload error: {}", e.getMessage());
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    public List<StoredFile> storeAll(List<MultipartFile> files) {
        return files.stream().map(this::store).toList();
    }

    // -------- 预签名 URL（兼容公开/私有 bucket，同时修正旧域名失效问题） --------

    public String generatePresignedUrl(String storedUrl) {
        // 从存量 URL 提取 key（兼容任意旧域名），用当前配置 domain 重建，再签名
        String key = extractKeyFromAnyUrl(storedUrl);
        String freshUrl = key != null ? trimSlash(oss.getDomain()) + "/" + encodePath(key) : storedUrl;
        if (oss.getAccessKey().isBlank() || oss.getSecretKey().isBlank()) {
            return freshUrl;
        }
        Auth auth = Auth.create(oss.getAccessKey(), oss.getSecretKey());
        return auth.privateDownloadUrl(freshUrl, oss.getPresignExpireSeconds());
    }

    // -------- 删除 --------

    public void delete(String storedUrl) {
        String key = extractKey(storedUrl);
        if (key == null) return;
        if (oss.getAccessKey().isBlank() || oss.getSecretKey().isBlank() || oss.getBucket().isBlank()) {
            log.warn("七牛配置不完整，跳过物理删除：key={}", key);
            return;
        }
        try {
            Auth auth = Auth.create(oss.getAccessKey(), oss.getSecretKey());
            BucketManager bm = new BucketManager(auth, Configuration.create(Region.autoRegion()));
            Response resp = bm.delete(oss.getBucket(), key);
            if (!resp.isOK()) {
                log.warn("七牛删除失败：key={} status={}", key, resp.statusCode);
            } else {
                log.info("OSS delete success, key={}", key);
            }
        } catch (Exception e) {
            log.warn("OSS delete failed: {}", e.getMessage());
        }
    }

    // -------- 工具 --------

    private String publicUrl(String key) {
        return trimSlash(oss.getDomain()) + "/" + encodePath(key);
    }

    private String trimSlash(String s) {
        return s == null ? "" : s.replaceAll("/+$", "");
    }

    private String encodePath(String key) {
        return URLEncoder.encode(key, StandardCharsets.UTF_8)
                .replace("+", "%20").replace("%2F", "/");
    }

    private String extractKey(String url) {
        if (url == null) return null;
        String prefix = trimSlash(oss.getDomain()) + "/";
        return url.startsWith(prefix) ? url.substring(prefix.length()) : null;
    }

    // 兼容任意旧域名：先尝试配置域名前缀，再从 URI path 中提取 key
    private String extractKeyFromAnyUrl(String url) {
        if (url == null) return null;
        String key = extractKey(url);
        if (key != null) return key;
        try {
            String path = URI.create(url).getPath();
            if (path != null && path.startsWith("/")) return path.substring(1);
        } catch (Exception ignored) {}
        return null;
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BusinessException("文件为空");
        if (file.getSize() > MAX_SIZE) throw new BusinessException("文件超过 10MB 限制");
        String ct = file.getContentType();
        if (ct == null || !ALLOWED_TYPES.contains(ct.toLowerCase()))
            throw new BusinessException("仅支持 JPG / PNG / GIF / WebP / BMP 格式");
    }

    private String getExt(String filename) {
        if (filename != null && filename.contains("."))
            return filename.substring(filename.lastIndexOf('.')).toLowerCase();
        return "";
    }

    public record StoredFile(String url, String filename, long size) {}
}
