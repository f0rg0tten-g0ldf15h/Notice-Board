package com.texas.Notices.Controllers;

import com.texas.Notices.DTO.Request.CreateReportRequest;
import com.texas.Notices.Services.NoticeService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/bod")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @PostMapping(
            value = "/reports",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> postReport(
            @RequestParam Long userId,
            @RequestParam String description,
            @RequestParam Long departmentId,
            @RequestPart("file") MultipartFile file
    ) {
        CreateReportRequest request = new CreateReportRequest();
        request.setDescription(description);
        request.setDepartmentId(departmentId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(noticeService.postReport(
                        userId,
                        request,
                        file
                ));
    }
}