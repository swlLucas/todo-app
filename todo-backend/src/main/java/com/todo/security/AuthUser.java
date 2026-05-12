package com.todo.security;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthUser {
    private Long id;
    private String username;
    private String role;  // "admin" | "user" | "guest"
}
