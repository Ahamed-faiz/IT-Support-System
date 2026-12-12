package com.faiz.ItSupport.DTO;


import com.faiz.ItSupport.Entity.Role;
import com.faiz.ItSupport.Entity.User;
import java.time.LocalDateTime;

public record UserResponse(Long id, String fullName, String email, Role role,
                           boolean active, LocalDateTime createdAt) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(),
                u.getRole(), u.isActive(), u.getCreatedAt());
    }
}