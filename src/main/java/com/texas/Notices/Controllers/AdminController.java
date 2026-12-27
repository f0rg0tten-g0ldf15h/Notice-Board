package com.texas.Notices.Controllers;

import com.texas.Notices.DTO.Response.AdminReportResponse;
import com.texas.Notices.Entities.Notice;
import com.texas.Notices.Services.AdminService;
import com.texas.Notices.Services.NoticeService;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final NoticeService noticeService;
    private final AdminService adminService;

    @GetMapping("/reports")
    public ResponseEntity<List<AdminReportResponse>> getBodReports() {
        return ResponseEntity.ok(noticeService.getBodReports());
    }

    @PostMapping(
            value = "/notices",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Notice> postNotice(
            @RequestParam Long userId,
            @RequestParam String description,
            @RequestParam Long departmentId,
            @RequestPart(value = "file", required = false)
            MultipartFile file
    ) {
        Notice notice = adminService.postNotice(
                userId,
                description,
                departmentId,
                file
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(notice);
    }

    @GetMapping("/reports/{id}/file")
    public ResponseEntity<Resource> getReportFile(@PathVariable Long id) {

        Resource file = adminService.getReportFile(id);

        MediaType mediaType = MediaTypeFactory
                .getMediaType(file)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(file.getFilename())
                                .build()
                                .toString()
                )
                .body(file);
    }
}