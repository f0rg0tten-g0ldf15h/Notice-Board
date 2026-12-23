package com.texas.Notices.DTO.Response;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class NoticeResponse {

    private Long id;
    private String description;
    private String department;
    private String createdBy;
    private Date date;
}