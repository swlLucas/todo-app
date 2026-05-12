package com.todo.security;

import com.todo.exception.UnauthorizedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SecurityUtilsTest {

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void currentUser_authenticated_returnsUser() {
        AuthUser expected = new AuthUser(1L, "alice", "user");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(expected, null, List.of()));

        AuthUser result = SecurityUtils.currentUser();

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("alice");
        assertThat(result.getRole()).isEqualTo("user");
    }

    @Test
    void currentUser_noAuth_throws() {
        SecurityContextHolder.clearContext();

        assertThatThrownBy(SecurityUtils::currentUser)
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("未登录");
    }

    @Test
    void currentUser_wrongPrincipalType_throws() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("not-an-authuser", null, List.of()));

        assertThatThrownBy(SecurityUtils::currentUser)
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("未登录");
    }

    @Test
    void currentUser_nullAuthentication_throws() {
        SecurityContextHolder.getContext().setAuthentication(null);

        assertThatThrownBy(SecurityUtils::currentUser)
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("未登录");
    }

    @Test
    void currentUserId_authenticated_returnsId() {
        AuthUser user = new AuthUser(42L, "bob", "admin");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, List.of()));

        Long id = SecurityUtils.currentUserId();

        assertThat(id).isEqualTo(42L);
    }
}
