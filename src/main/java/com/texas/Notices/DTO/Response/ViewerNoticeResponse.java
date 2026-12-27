package com.texas.Notices.DTO.Response;

import java.util.Date;

public record ViewerNoticeResponse (
    Long id,
    String description,
    String department,
    String postedBy,
    Date date,
    String fileUrl
) {}