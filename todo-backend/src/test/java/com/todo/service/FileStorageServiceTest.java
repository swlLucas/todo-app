package com.todo.service;

import com.todo.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileStorageServiceTest {

    @Mock S3Client s3Client;
    @InjectMocks FileStorageService fileStorageService;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(fileStorageService, "endpoint", "https://oss.example.com");
        ReflectionTestUtils.setField(fileStorageService, "accessKey", "ak");
        ReflectionTestUtils.setField(fileStorageService, "secretKey", "sk");
        ReflectionTestUtils.setField(fileStorageService, "bucket", "test-bucket");
        ReflectionTestUtils.setField(fileStorageService, "baseUrl", "https://oss.example.com/test-bucket");
        ReflectionTestUtils.setField(fileStorageService, "region", "cn-east-1");
        ReflectionTestUtils.setField(fileStorageService, "presignExpireSeconds", 3600L);
    }

    // ── store ─────────────────────────────────────────────────────────────────

    @Test
    void store_validJpeg_returnsStoredFile() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("photo.jpg");
        when(file.getContentType()).thenReturn("image/jpeg");
        when(file.getSize()).thenReturn(1024L);
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[1024]));
        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().build());

        FileStorageService.StoredFile result = fileStorageService.store(file);

        assertThat(result.filename()).isEqualTo("photo.jpg");
        assertThat(result.size()).isEqualTo(1024L);
        assertThat(result.url()).startsWith("https://oss.example.com/test-bucket/uploads/");
        assertThat(result.url()).endsWith(".jpg");
        verify(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void store_pngWithoutExtension_usesDefaultExt() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("image");
        when(file.getContentType()).thenReturn("image/png");
        when(file.getSize()).thenReturn(512L);
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[512]));
        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().build());

        FileStorageService.StoredFile result = fileStorageService.store(file);

        assertThat(result.filename()).isEqualTo("image");
    }

    @Test
    void store_invalidContentType_throws() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getContentType()).thenReturn("application/pdf");
        when(file.getSize()).thenReturn(100L);
        when(file.isEmpty()).thenReturn(false);

        assertThatThrownBy(() -> fileStorageService.store(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("仅支持");
    }

    @Test
    void store_nullContentType_throws() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getContentType()).thenReturn(null);
        when(file.getSize()).thenReturn(100L);
        when(file.isEmpty()).thenReturn(false);

        assertThatThrownBy(() -> fileStorageService.store(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("仅支持");
    }

    @Test
    void store_fileTooLarge_throws() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getSize()).thenReturn(11L * 1024 * 1024); // 11MB
        when(file.isEmpty()).thenReturn(false);

        assertThatThrownBy(() -> fileStorageService.store(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("超过 10MB");
    }

    @Test
    void store_emptyFile_throws() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(true);

        assertThatThrownBy(() -> fileStorageService.store(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("文件为空");
    }

    @Test
    void store_nullFile_throws() {
        assertThatThrownBy(() -> fileStorageService.store(null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("文件为空");
    }

    @Test
    void store_s3ClientThrows_throwsBusinessException() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("doc.jpg");
        when(file.getContentType()).thenReturn("image/jpeg");
        when(file.getSize()).thenReturn(100L);
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[100]));
        doThrow(new RuntimeException("OSS error")).when(s3Client)
                .putObject(any(PutObjectRequest.class), any(RequestBody.class));

        assertThatThrownBy(() -> fileStorageService.store(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("文件上传失败");
    }

    // ── storeAll ───────────────────────────────────────────────────────────────

    @Test
    void storeAll_multipleFiles_returnsAll() throws Exception {
        MultipartFile f1 = mock(MultipartFile.class);
        when(f1.getOriginalFilename()).thenReturn("a.jpg");
        when(f1.getContentType()).thenReturn("image/jpeg");
        when(f1.getSize()).thenReturn(100L);
        when(f1.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[100]));

        MultipartFile f2 = mock(MultipartFile.class);
        when(f2.getOriginalFilename()).thenReturn("b.png");
        when(f2.getContentType()).thenReturn("image/png");
        when(f2.getSize()).thenReturn(200L);
        when(f2.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[200]));

        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().build());

        var results = fileStorageService.storeAll(List.of(f1, f2));

        assertThat(results).hasSize(2);
        assertThat(results.get(0).filename()).isEqualTo("a.jpg");
        assertThat(results.get(1).filename()).isEqualTo("b.png");
        verify(s3Client, times(2)).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    // ── generatePresignedUrl ───────────────────────────────────────────────────

    @Test
    void generatePresignedUrl_nullUrl_returnsNull() {
        String result = fileStorageService.generatePresignedUrl(null);
        assertThat(result).isNull();
    }

    @Test
    void generatePresignedUrl_invalidUrl_returnsOriginal() {
        String result = fileStorageService.generatePresignedUrl("not-a-stored-url");
        assertThat(result).isEqualTo("not-a-stored-url");
    }

    @Test
    void generatePresignedUrl_validUrl_returnsSignedUrl() {
        // S3Presigner generates a signed URL locally without network calls
        String url = "https://oss.example.com/test-bucket/uploads/2026/05/10/test.jpg";
        String result = fileStorageService.generatePresignedUrl(url);
        // URL should have been signed (contains query params with signature)
        assertThat(result).startsWith(url);
        assertThat(result).contains("X-Amz-Signature=");
        assertThat(result).contains("X-Amz-Expires=3600");
    }

    // ── delete ─────────────────────────────────────────────────────────────────

    @Test
    void delete_validUrl_callsS3Delete() {
        String url = "https://oss.example.com/test-bucket/uploads/2026/05/10/delete-me.jpg";

        fileStorageService.delete(url);

        verify(s3Client).deleteObject(any(DeleteObjectRequest.class));
    }

    @Test
    void delete_nullUrl_doesNothing() {
        fileStorageService.delete(null);
        verify(s3Client, never()).deleteObject(any(DeleteObjectRequest.class));
    }

    @Test
    void delete_invalidUrl_doesNothing() {
        fileStorageService.delete("not-a-stored-url");
        verify(s3Client, never()).deleteObject(any(DeleteObjectRequest.class));
    }

    @Test
    void delete_s3Throws_doesNotPropagate() {
        String url = "https://oss.example.com/test-bucket/uploads/2026/05/10/ignore.jpg";
        doThrow(new RuntimeException("S3 error")).when(s3Client)
                .deleteObject((DeleteObjectRequest) any());

        assertThatCode(() -> fileStorageService.delete(url))
                .doesNotThrowAnyException();
    }
}
