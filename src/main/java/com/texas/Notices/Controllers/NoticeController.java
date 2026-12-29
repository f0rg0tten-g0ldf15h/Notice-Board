package com.texas.Notices.Controllers;

import com.texas.Notices.DTO.Request.CreateReportRequest;
import com.texas.Notices.DTO.Response.NoticeResponse;
import com.texas.Notices.Security.CustomUserPrincipal;
import com.texas.Notices.Services.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/bod")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(
        name = "BOD",
        description = "Endpoints available to Board of Directors members"
)
public class NoticeController {

    private final NoticeService noticeService;

    @PostMapping(
            value = "/reports",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(
            summary = "Post a departmental report",
            description = """
            Allows an authenticated BOD member to publish a report
            for a selected department.

            Accepted file formats: PDF, JPEG, PNG, WEBP.
            """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Report successfully created"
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
                    description = "User does not have BOD privileges"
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
    public ResponseEntity<NoticeResponse> postReport(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam String department,
            @RequestPart("file") MultipartFile file
    ) {
        CreateReportRequest request = new CreateReportRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setDepartment(department);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(noticeService.postReport(
                        principal.id(),
                        request,
                        file
                ));
    }
}