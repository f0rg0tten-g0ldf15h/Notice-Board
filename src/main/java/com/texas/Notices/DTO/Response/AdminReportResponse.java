package com.texas.Notices.DTO.Response;

import com.texas.Notices.Entities.ReportStatus;

import java.util.Date;

public record AdminReportResponse(
        Long id,
        String title,
        String description,
        String department,
        String postedBy,
        Date date,
        ReportStatus status,
        String fileUrl
) {}