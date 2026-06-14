package com.todo.security;

import com.todo.entity.User;
import com.todo.mapper.UserMapper;
import com.todo.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserAccessGuard {

    private final StringRedisTemplate redis;
    private final UserMapper userMapper;

    public boolean canAccess(Long userId) {
        if (userId == null) {
            return false;
        }
        Boolean disabled = redis.opsForSet().isMember(AdminService.DISABLED_USERS_KEY, userId.toString());
        if (Boolean.TRUE.equals(disabled)) {
            return false;
        }
        User user = userMapper.selectById(userId);
        return user != null && !Boolean.FALSE.equals(user.getEnabled());
    }
}
