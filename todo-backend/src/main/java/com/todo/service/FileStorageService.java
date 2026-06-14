package com.todo.service;

import com.qiniu.http.Response;
import com.qiniu.storage.BucketManager;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import com.todo.config.OssConfig;
import com.todo.entity.FileObject;
import com.todo.exception.BusinessException;
import com.todo.mapper.FileObjectMapper;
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
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final OssConfig oss;
    private final FileObjectMapper fileObjectMapper;

    private final UploadManager uploadManager =
            new UploadManager(Configuration.create(Region.autoRegion()));

    private static final Map<String, String> EXT_BY_MIME = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/gif", ".gif",
            "image/webp", ".webp",
            "image/bmp", ".bmp"
    );
    private static final long MAX_SIZE = 10 * 1024 * 1024L;

    // -------- 上传 --------

    public StoredFile store(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BusinessException("文件为空");
        if (file.getSize() > MAX_SIZE) throw new BusinessException("文件超过 10MB 限制");

        byte[] bytes;
        try {
            bytes = file.getInputStream().readAllBytes();
        } catch (IOException e) {
            log.error("OSS upload IO failed", e);
            throw new BusinessException("文件上传失败，请稍后重试");
        }
        if (bytes.length > MAX_SIZE) throw new BusinessException("文件超过 10MB 限制");

        // 以文件真实魔数判定类型，不信任客户端 Content-Type 和原始扩展名（防伪装文件导致存储型 XSS）
        String mime = detectImageType(bytes);
        if (mime == null) throw new BusinessException("仅支持 JPG / PNG / GIF / WebP / BMP 格式");
        String ext = EXT_BY_MIME.get(mime);

        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String key     = trimSlash(oss.getPrefix()) + "/" + dateDir + "/"
                         + UUID.randomUUID().toString().replace("-", "") + ext;
        try {
            Auth auth    = Auth.create(oss.getAccessKey(), oss.getSecretKey());
            String token = auth.uploadToken(oss.getBucket(), key);
            Response resp = uploadManager.put(bytes, key, token, null, mime, false);
            if (!resp.isOK()) {
                log.error("七牛上传失败：key={} status={} body={}", key, resp.statusCode, resp.bodyString());
                throw new BusinessException("文件上传失败，请稍后重试");
            }
            log.info("OSS upload success, key={}", key);
            String url = publicUrl(key);
            if (userId != null) {
                fileObjectMapper.insert(FileObject.builder()
                        .userId(userId)
                        .objectKey(key)
                        .url(url)
                        .filename(file.getOriginalFilename())
                        .size(file.getSize())
                        .contentType(mime)
                        .build());
            }
            return new StoredFile(url, file.getOriginalFilename(), file.getSize());
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("OSS upload error", e);
            throw new BusinessException("文件上传失败，请稍后重试");
        }
    }

    public List<StoredFile> storeAll(Long userId, List<MultipartFile> files) {
        return files.stream().map(file -> store(userId, file)).toList();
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
    public String extractObjectKey(String url) {
        return extractKeyFromAnyUrl(url);
    }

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

    // 根据文件头魔数判定真实图片类型，无法识别返回 null
    private String detectImageType(byte[] b) {
        if (b == null || b.length < 12) return null;
        // JPEG: FF D8 FF
        if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return "image/jpeg";
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if ((b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) return "image/png";
        // GIF: "GIF87a" / "GIF89a"
        if (b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8'
                && (b[4] == '7' || b[4] == '9') && b[5] == 'a') return "image/gif";
        // WebP: "RIFF"...."WEBP"
        if (b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "image/webp";
        // BMP: "BM"
        if (b[0] == 'B' && b[1] == 'M') return "image/bmp";
        return null;
    }

    public record StoredFile(String url, String filename, long size) {}
}
