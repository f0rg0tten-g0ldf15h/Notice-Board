package com.texas.Notices.DTO.Response;

import java.time.LocalDate;
import java.util.Date;

public record ViewerNoticeResponse (
    Long id,
    String title,
    String description,
    String department,
    String postedBy,
    Date date,
    LocalDate expiryDate,
    String fileUrl
) {}