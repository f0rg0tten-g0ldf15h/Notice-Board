package com.texas.Notices.DTO.Response;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

public record NoticeResponse(
    Long id,
    String description,
    String department,
    String createdBy,
    Date date
){}