package com.texas.Notices.DTO.Response;

import com.texas.Notices.Entities.ReportStatus;

import java.time.LocalDate;
import java.util.Date;

public record NoticeResponse(
    Long id,
    String title,
    String description,
    String department,
    String createdBy,
    Date date,
    LocalDate expiryDate,
    ReportStatus status
){}