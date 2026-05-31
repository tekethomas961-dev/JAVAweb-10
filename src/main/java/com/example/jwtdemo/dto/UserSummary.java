package com.example.jwtdemo.dto;

import java.util.List;

import com.example.jwtdemo.entity.User;

public record UserSummary(
        Long id,
        String username,
        String email,
        boolean enabled,
        List<String> roles
) {
    public static UserSummary from(User user) {
        return new UserSummary(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getEnabled() == null || user.getEnabled(),
                user.getRoles().stream().map(role -> role.getName()).toList()
        );
    }
}
