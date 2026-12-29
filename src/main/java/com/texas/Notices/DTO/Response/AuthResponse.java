package com.texas.Notices.DTO.Response;

import com.texas.Notices.Entities.Role;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresIn,
        Long userId,
        String name,
        String email,
        Role role,
        Long departmentId,
        String departmentName
) {}
