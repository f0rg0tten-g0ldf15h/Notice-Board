package com.texas.Notices.Controllers;

import com.texas.Notices.DTO.Response.DepartmentResponse;
import com.texas.Notices.Repositories.DepartmentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(
        name = "Departments",
        description = "Endpoints for listing available departments"
)
public class DepartmentController {

    private final DepartmentRepository departmentRepository;

    @GetMapping
    @Transactional(readOnly = true)
    @Operation(
            summary = "List department names",
            description = "Retrieves all departments sorted alphabetically for use when posting reports, notices, or creating accounts."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Departments successfully retrieved"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not have BOD or ADMIN privileges"
            )
    })
    public ResponseEntity<List<DepartmentResponse>> getDepartments() {
        List<DepartmentResponse> departments = departmentRepository.findAllByOrderByNameAsc()
                .stream()
                .map(dept -> new DepartmentResponse(dept.getId(), dept.getName()))
                .toList();
        return ResponseEntity.ok(departments);
    }
}
