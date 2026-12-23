package com.texas.Notices.DTO.Request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateReportRequest {


    @Schema(
            description = "Description of the report",
            example = "Monthly departmental performance report",
            requiredMode = Schema.RequiredMode.REQUIRED
    )

    @NotBlank
    private String description;

    @NotNull
    private Long departmentId;
}