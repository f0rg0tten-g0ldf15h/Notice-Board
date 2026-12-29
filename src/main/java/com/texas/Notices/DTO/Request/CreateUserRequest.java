package com.texas.Notices.DTO.Request;

import com.texas.Notices.Entities.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @Schema(description = "Full name of the user", example = "Jane Doe")
        @NotBlank(message = "Name is required")
        String name,

        @Schema(description = "Unique email address", example = "jane.doe@example.com")
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        @Schema(description = "Initial password (at least 8 characters)", example = "StrongPass123")
        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String password,

        @Schema(description = "Department ID the user belongs to", example = "1")
        @NotNull(message = "Department ID is required")
        Long departmentId,

        @Schema(description = "Role assigned to the account", example = "BOD")
        @NotNull(message = "Role is required")
        Role role
) {}
