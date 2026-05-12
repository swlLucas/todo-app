package com.todo.service;

import com.todo.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final S3Client s3Client;

    @Value("${app.oss.endpoint}")
    private String endpoint;

    @Value("${app.oss.access-key}")
    private String accessKey;

    @Value("${app.oss.secret-key}")
    private String secretKey;

    @Value("${app.oss.bucket}")
    private String bucket;

    @Value("${app.oss.base-url}")
    private String baseUrl;

    @Value("${app.oss.region:cn-east-1}")
    private String region;

    @Value("${app.oss.presign-expire-seconds:3600}")
    private long presignExpireSeconds;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp"
    );
    private static final long MAX_SIZE = 10 * 1024 * 1024L;

    // -------- 上传 --------

    public StoredFile store(MultipartFile file) {
        validate(file);

        String ext     = getExt(file.getOriginalFilename());
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String key     = "uploads/" + dateDir + "/" + UUID.randomUUID().toString().replace("-", "") + ext;

        try {
            s3Client.putObject(
                PutObjectRequest.builder()
                    .bucket(bucket).key(key)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build(),
                RequestBody.fromInputStream(file.getInputStream(), file.getSize())
            );
            // 存储 key，访问时动态生成预签名 URL
            String storedUrl = baseUrl + "/" + key;
            log.info("OSS upload success, key={}", key);
            return new StoredFile(storedUrl, file.getOriginalFilename(), file.getSize());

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

    // -------- 生成预签名访问 URL --------

    public String generatePresignedUrl(String storedUrl) {
        if (storedUrl == null) return null;
        String key = extractKey(storedUrl);
        if (key == null) return storedUrl;

        try (S3Presigner presigner = S3Presigner.builder()
                .endpointOverride(URI.create(endpoint))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true)
                        .chunkedEncodingEnabled(false)
                        .build())
                .region(Region.of(region))
                .build()) {

            return presigner.presignGetObject(
                GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofSeconds(presignExpireSeconds))
                    .getObjectRequest(r -> r.bucket(bucket).key(key))
                    .build()
            ).url().toString();

        } catch (Exception e) {
            log.warn("Generate presigned url failed for key={}: {}", key, e.getMessage());
            return storedUrl;
        }
    }

    // -------- 删除 --------

    public void delete(String storedUrl) {
        String key = extractKey(storedUrl);
        if (key == null) return;
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
            log.info("OSS delete success, key={}", key);
        } catch (Exception e) {
            log.warn("OSS delete failed: {}", e.getMessage());
        }
    }

    // -------- 私有工具 --------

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

    private String extractKey(String url) {
        if (url == null) return null;
        int idx = url.indexOf("uploads/");
        return idx >= 0 ? url.substring(idx) : null;
    }

    public record StoredFile(String url, String filename, long size) {}
}
