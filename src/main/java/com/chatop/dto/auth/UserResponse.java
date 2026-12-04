package com.chatop.dto.auth;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.chatop.entity.User;

public record UserResponse(
        Integer id,
        String name,
        String email,
        @JsonProperty("created_at") LocalDateTime createdAt,
        @JsonProperty("updated_at") LocalDateTime updatedAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }
}
