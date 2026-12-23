package com.texas.Notices.Controllers;

import com.texas.Notices.DTO.Request.CreateReportRequest;
import com.texas.Notices.Services.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/bod")
@RequiredArgsConstructor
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
            Allows a BOD member to publish a report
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
                    responseCode = "403",
                    description = "User does not have BOD privileges"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User or department not found"
            )
    })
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