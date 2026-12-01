package com.example.trabalho.security.service;

public record AuthResult(
        Long userId,
        String token
) {
}