package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.User;

public record LoginResponse(String token, UserResponse user) {
    public static LoginResponse from(String token, User user) {
        return new LoginResponse(token, UserResponse.from(user));
    }
}
