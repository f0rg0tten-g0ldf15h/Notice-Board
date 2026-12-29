package com.texas.Notices.DTO.Request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateReportRequest {

    @Schema(
            description = "Title of the report",
            example = "Q4 Departmental Performance Report",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Title is required")
    private String title;

    @Schema(
            description = "Optional description of the report",
            example = "Monthly departmental performance report",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    private String description;

    @Schema(
            description = "Name of the department",
            example = "Administration",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Department name is required")
    private String department;
}