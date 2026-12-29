package com.texas.Notices.Controllers;

import com.texas.Notices.DTO.Request.CreateUserRequest;
import com.texas.Notices.DTO.Request.UpdateReportStatusRequest;
import com.texas.Notices.DTO.Response.AdminReportResponse;
import com.texas.Notices.DTO.Response.NoticeResponse;
import com.texas.Notices.DTO.Response.UserResponse;
import com.texas.Notices.Entities.NoticeType;
import com.texas.Notices.Entities.ReportStatus;
import com.texas.Notices.Security.CustomUserPrincipal;
import com.texas.Notices.Services.AdminService;
import com.texas.Notices.Services.NoticeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(
        name = "Admin",
        description = "Endpoints available to administrators"
)
public class AdminController {

    private final NoticeService noticeService;
    private final AdminService adminService;

    @PostMapping("/users")
    @Operation(
            summary = "Create a user account",
            description = "Allows an authenticated admin to create an ADMIN, BOD, or VIEWERS account assigned to a department."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "User account successfully created"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or email already registered"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not have ADMIN privileges"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Department not found"
            )
    })
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createUser(request));
    }

    @GetMapping("/reports")
    @Operation(
            summary = "List BOD reports",
            description = "Retrieves reports submitted by Board of Directors members, ordered by most recent first. Optionally filter by status (PENDING or REVIEWED)."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Reports successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid status filter"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not have ADMIN privileges"
            )
    })
    public ResponseEntity<List<AdminReportResponse>> getBodReports(
            @RequestParam(required = false) ReportStatus status
    ) {
        return ResponseEntity.ok(noticeService.getBodReports(status));
    }

    @PatchMapping("/reports/{id}/status")
    @Operation(
            summary = "Update BOD report status",
            description = "Allows an authenticated admin to mark a BOD report as PENDING or REVIEWED."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Report status successfully updated"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid status value"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not have ADMIN privileges"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Report not found"
            )
    })
    public ResponseEntity<AdminReportResponse> updateReportStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReportStatusRequest request
    ) {
        return ResponseEntity.ok(noticeService.updateReportStatus(id, request.status()));
    }

    @PostMapping(
            value = "/notices",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(
            summary = "Post a public notice",
            description = """
            Allows an authenticated admin to publish a notice for a selected department.

            Optional expiryDate (ISO format YYYY-MM-DD): notices are automatically deleted the day after expiryDate.
            File attachment is optional. Accepted file formats: PDF, JPEG, PNG, WEBP.
            """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Notice successfully created"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or unsupported file"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not have ADMIN privileges"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User or department not found"
            ),
            @ApiResponse(
                    responseCode = "413",
                    description = "Uploaded file exceeds the maximum allowed size"
            )
    })
    public ResponseEntity<NoticeResponse> postNotice(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam String department,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate expiryDate,
            @RequestPart(value = "file", required = false)
            MultipartFile file
    ) {
        NoticeResponse notice = adminService.postNotice(
                principal.id(),
                title,
                description,
                department,
                expiryDate,
                file
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(notice);
    }

    @GetMapping("/reports/{id}/file")
    @Operation(
            summary = "View a report attachment",
            description = "Streams the file attached to the specified BOD report inline."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Report file successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid file path"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not have ADMIN privileges"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Report or report file not found"
            )
    })
    public ResponseEntity<Resource> getReportFile(@PathVariable Long id) {
        Resource file = noticeService.getFileByType(id, NoticeType.REPORT);
        return FileResponseHelper.inline(file);
    }
}