package com.texas.Notices.Controllers;

import com.texas.Notices.DTO.Response.ViewerNoticeResponse;
import com.texas.Notices.Services.NoticeService;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/viewers")
@RequiredArgsConstructor
public class ViewerController {

    private final NoticeService noticeService;

    @GetMapping("/notices")
    public ResponseEntity<List<ViewerNoticeResponse>> getPublicNotices() {
        return ResponseEntity.ok(noticeService.getPublicNotices());
    }

    @GetMapping("/notices/{id}/file")
    public ResponseEntity<Resource> getNoticeFile(@PathVariable Long id) {

        Resource file = noticeService.getNoticeFile(id);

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