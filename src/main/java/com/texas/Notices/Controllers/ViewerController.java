package com.texas.Notices.Controllers;

import com.texas.Notices.DTO.Response.ViewerNoticeResponse;
import com.texas.Notices.Entities.NoticeType;
import com.texas.Notices.Entities.Role;
import com.texas.Notices.Security.CustomUserPrincipal;
import com.texas.Notices.Services.NoticeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/viewers")
@RequiredArgsConstructor
@Tag(
        name = "Viewers",
        description = "Endpoints available to public notice board viewers"
)
public class ViewerController {

    private final NoticeService noticeService;

    @GetMapping("/notices")
    @Operation(
            summary = "List public notices",
            description = """
            Retrieves published notices ordered by most recent first.

            Unauthenticated or unauthorized callers receive all public notices.
            Authenticated VIEWERS receive only notices belonging to their department.
            """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Notices successfully retrieved"
            )
    })
    public ResponseEntity<List<ViewerNoticeResponse>> getPublicNotices(
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        Long departmentId = resolveViewerDepartmentId(principal);
        return ResponseEntity.ok(noticeService.getPublicNotices(departmentId));
    }

    @GetMapping("/notices/{id}/file")
    @Operation(
            summary = "View a notice attachment",
            description = """
            Streams the file attached to the specified public notice inline.

            Authenticated VIEWERS can only access attachments for notices in their department.
            """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Notice file successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid file path"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Notice belongs to a different department"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Notice or notice file not found"
            )
    })
    public ResponseEntity<Resource> getNoticeFile(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        Long departmentId = resolveViewerDepartmentId(principal);
        Resource file = noticeService.getFileByType(id, NoticeType.NOTICE, departmentId);
        return FileResponseHelper.inline(file);
    }

    private Long resolveViewerDepartmentId(CustomUserPrincipal principal) {
        if (principal != null && principal.role() == Role.VIEWERS) {
            return principal.departmentId();
        }
        return null;
    }
}