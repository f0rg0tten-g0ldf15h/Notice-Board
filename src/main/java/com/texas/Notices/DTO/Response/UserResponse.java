package com.texas.Notices.DTO.Response;

import com.texas.Notices.Entities.Role;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        Long departmentId,
        String departmentName
) {}
