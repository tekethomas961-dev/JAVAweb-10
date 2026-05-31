package com.example.jwtdemo.dto;

import java.util.List;

public record JwtResponse(
        String token,
        String type,
        String refreshToken,
        Long id,
        String username,
        String email,
        List<String> roles
) {
    public JwtResponse(String token, String refreshToken, Long id, String username, String email, List<String> roles) {
        this(token, "Bearer", refreshToken, id, username, email, roles);
    }
}
