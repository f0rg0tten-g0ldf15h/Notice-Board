package com.texas.Notices.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateReportRequest {

    @NotBlank
    private String description;

    @NotNull
    private Long departmentId;
}