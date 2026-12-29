package com.texas.Notices.DTO.Request;

import com.texas.Notices.Entities.ReportStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateReportStatusRequest(
        @Schema(
                description = "Updated review status of the BOD report",
                example = "REVIEWED",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "Status is required")
        ReportStatus status
) {}
