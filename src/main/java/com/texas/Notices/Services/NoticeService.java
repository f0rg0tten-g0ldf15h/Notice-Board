package com.texas.Notices.Services;

import com.texas.Notices.DTO.Request.CreateReportRequest;
import com.texas.Notices.DTO.Response.AdminReportResponse;
import com.texas.Notices.DTO.Response.NoticeResponse;
import com.texas.Notices.DTO.Response.ViewerNoticeResponse;
import com.texas.Notices.Entities.*;
import com.texas.Notices.Exceptions.BadRequestException;
import com.texas.Notices.Exceptions.ForbiddenException;
import com.texas.Notices.Exceptions.ResourceNotFoundException;
import com.texas.Notices.FileStorage.FileStorageService;
import com.texas.Notices.Repositories.*;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeRepository noticeRepository;
    private final UserRepository usersRepository;
    private final DepartmentRepository departmentRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public NoticeResponse postReport(
            Long userId,
            CreateReportRequest request,
            MultipartFile file
    ) {

        // 0. Validate title and department
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new BadRequestException("Title is required");
        }
        if (request.getDepartment() == null || request.getDepartment().isBlank()) {
            throw new BadRequestException("Department name is required");
        }

        // 1. Find the BOD member
        Users user = usersRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        // 2. Check BOD privileges
        if (user.getRole() != Role.BOD) {
            throw new ForbiddenException(
                    "Only BOD members can post reports"
            );
        }

        // 3. Find the department selected by BOD
        String departmentName = request.getDepartment().trim();
        Department department =
                departmentRepository.findByNameIgnoreCase(departmentName)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Department not found: " + departmentName
                                ));

        // 4. Store the uploaded report
        String filePath =
                fileStorageService.storeFile(file);

        // 5. Create the Notice entity
        Notice notice = new Notice();

        notice.setTitle(request.getTitle().trim());
        notice.setDescription(
                request.getDescription() != null && !request.getDescription().isBlank()
                        ? request.getDescription().trim()
                        : null
        );
        notice.setDepartment(department);
        notice.setCreatedBy(user);
        notice.setFilePath(filePath);
        notice.setDate(new Date());
        notice.setType(NoticeType.REPORT);
        notice.setStatus(ReportStatus.PENDING);

        // 6. Save and map to response DTO
        Notice saved = noticeRepository.save(notice);
        return new NoticeResponse(
                saved.getId(),
                saved.getTitle(),
                saved.getDescription(),
                department.getName(),
                user.getName(),
                saved.getDate(),
                saved.getExpiryDate(),
                saved.getStatus()
        );
    }


    @Transactional(readOnly = true)
    public List<AdminReportResponse> getBodReports(ReportStatus status) {

        List<Notice> reports = status != null
                ? noticeRepository.findByTypeAndStatusOrderByDateDesc(NoticeType.REPORT, status)
                : noticeRepository.findByTypeOrderByDateDesc(NoticeType.REPORT);

        return reports.stream()
                .map(this::toAdminReportResponse)
                .toList();
    }

    @Transactional
    public AdminReportResponse updateReportStatus(Long reportId, ReportStatus status) {
        Notice report = noticeRepository.findById(reportId)
                .filter(item -> item.getType() == NoticeType.REPORT)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));

        report.setStatus(status);
        Notice saved = noticeRepository.save(report);
        return toAdminReportResponse(saved);
    }

    private AdminReportResponse toAdminReportResponse(Notice report) {
        return new AdminReportResponse(
                report.getId(),
                report.getTitle(),
                report.getDescription(),
                report.getDepartment().getName(),
                report.getCreatedBy().getName(),
                report.getDate(),
                report.getStatus() != null ? report.getStatus() : ReportStatus.PENDING,
                report.getFilePath() != null
                        ? "/api/admin/reports/" + report.getId() + "/file"
                        : null
        );
    }


    @Transactional(readOnly = true)
    public List<ViewerNoticeResponse> getPublicNotices(Long departmentId) {

        List<Notice> notices = departmentId != null
                ? noticeRepository.findByTypeAndDepartmentIdOrderByDateDesc(NoticeType.NOTICE, departmentId)
                : noticeRepository.findByTypeOrderByDateDesc(NoticeType.NOTICE);

        return notices.stream()
                .map(notice -> new ViewerNoticeResponse(
                        notice.getId(),
                        notice.getTitle(),
                        notice.getDescription(),
                        notice.getDepartment().getName(),
                        notice.getCreatedBy().getName(),
                        notice.getDate(),
                        notice.getExpiryDate(),
                        notice.getFilePath() != null
                                ? "/api/viewers/notices/" + notice.getId() + "/file"
                                : null
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public Resource getFileByType(Long id, NoticeType expectedType) {
        return getFileByType(id, expectedType, null);
    }

    @Transactional(readOnly = true)
    public Resource getFileByType(Long id, NoticeType expectedType, Long viewerDepartmentId) {
        String label = expectedType == NoticeType.REPORT ? "Report" : "Notice";

        Notice item = noticeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(label + " not found"));

        if (item.getType() != expectedType || item.getFilePath() == null) {
            throw new ResourceNotFoundException(label + " file not found");
        }

        if (viewerDepartmentId != null && !item.getDepartment().getId().equals(viewerDepartmentId)) {
            throw new ForbiddenException("You do not have access to notices from another department");
        }

        return fileStorageService.loadFile(item.getFilePath());
    }
}