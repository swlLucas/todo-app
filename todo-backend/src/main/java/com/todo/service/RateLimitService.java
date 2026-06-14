package com.todo.service;

import com.todo.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RateLimitService {

    private static final Duration ONE_MINUTE = Duration.ofMinutes(1);

    private final StringRedisTemplate redis;

    public void checkSearch(Long userId) {
        check(userId, "task-search", 60, ONE_MINUTE);
    }

    public void checkBulk(Long userId) {
        check(userId, "task-bulk", 20, ONE_MINUTE);
    }

    public void checkImport(Long userId) {
        check(userId, "data-import", 5, ONE_MINUTE);
    }

    public void checkUpload(Long userId) {
        check(userId, "file-upload", 30, ONE_MINUTE);
    }

    public void checkPresign(Long userId) {
        check(userId, "file-presign", 120, ONE_MINUTE);
    }

    public void checkSseTicket(Long userId) {
        check(userId, "sse-ticket", 30, ONE_MINUTE);
    }

    private void check(Long userId, String bucket, long maxRequests, Duration window) {
        if (userId == null) {
            throw new BusinessException(401, "Unauthorized");
        }

        long windowSeconds = window.toSeconds();
        long windowId = Instant.now().getEpochSecond() / windowSeconds;
        String key = "rate:" + bucket + ":" + userId + ":" + windowId;

        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1) {
            redis.expire(key, windowSeconds + 5, TimeUnit.SECONDS);
        }
        if (count != null && count > maxRequests) {
            throw new BusinessException(429, "Too many requests");
        }
    }
}
