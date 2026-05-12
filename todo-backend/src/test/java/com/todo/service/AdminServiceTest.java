package com.todo.service;

import com.todo.dto.AuthDto;
import com.todo.entity.User;
import com.todo.exception.BusinessException;
import com.todo.exception.NotFoundException;
import com.todo.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock UserMapper userMapper;
    @InjectMocks AdminService adminService;

    // ── listAllUsers ──────────────────────────────────────────────────────────

    @Test
    void listAllUsers_returnsMappedList() {
        List<User> users = List.of(
                user(1L, "alice", "alice@test.com", "guest"),
                user(2L, "bob",   "bob@test.com",   "admin")
        );
        when(userMapper.selectList(any())).thenReturn(users);

        List<AuthDto.UserInfo> result = adminService.listAllUsers();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getUsername()).isEqualTo("alice");
        assertThat(result.get(0).getRole()).isEqualTo("guest");
        assertThat(result.get(1).getUsername()).isEqualTo("bob");
        assertThat(result.get(1).getRole()).isEqualTo("admin");
    }

    @Test
    void listAllUsers_empty_returnsEmptyList() {
        when(userMapper.selectList(any())).thenReturn(List.of());

        assertThat(adminService.listAllUsers()).isEmpty();
    }

    // ── updateRole ────────────────────────────────────────────────────────────

    @Test
    void updateRole_toAdmin_success() {
        User user = user(1L, "alice", "alice@test.com", "guest");
        when(userMapper.selectById(1L)).thenReturn(user);

        adminService.updateRole(1L, "admin");

        assertThat(user.getRole()).isEqualTo("admin");
        verify(userMapper).updateById((User) user);
    }

    @Test
    void updateRole_toGuest_success() {
        User user = user(2L, "bob", "bob@test.com", "admin");
        when(userMapper.selectById(2L)).thenReturn(user);

        adminService.updateRole(2L, "guest");

        assertThat(user.getRole()).isEqualTo("guest");
        verify(userMapper).updateById((User) user);
    }

    @Test
    void updateRole_invalidRole_throws() {
        assertThatThrownBy(() -> adminService.updateRole(1L, "superuser"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("角色值非法");

        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void updateRole_nullRole_throws() {
        assertThatThrownBy(() -> adminService.updateRole(1L, null))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void updateRole_userNotFound_throws() {
        when(userMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> adminService.updateRole(99L, "admin"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("用户不存在");
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private User user(Long id, String username, String email, String role) {
        return User.builder().id(id).username(username).email(email).role(role).build();
    }
}
