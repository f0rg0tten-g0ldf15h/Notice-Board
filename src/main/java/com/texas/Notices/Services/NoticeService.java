package com.texas.Notices.Services;

import com.texas.Notices.DTO.Request.CreateReportRequest;
import com.texas.Notices.DTO.Response.AdminReportResponse;
import com.texas.Notices.DTO.Response.ViewerNoticeResponse;
import com.texas.Notices.Entities.*;
import com.texas.Notices.FileStorage.FileStorageService;
import com.texas.Notices.Repositories.*;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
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
    public Notice postReport(
            Long userId,
            CreateReportRequest request,
            MultipartFile file
    ) {

        // 1. Find the BOD member
        Users user = usersRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // 2. Check BOD privileges
        if (user.getRole() != Role.BOD) {
            throw new RuntimeException(
                    "Only BOD members can post reports"
            );
        }

        // 3. Find the department selected by BOD
        Department department =
                departmentRepository.findById(
                        request.getDepartmentId()
                ).orElseThrow(() ->
                        new RuntimeException(
                                "Department not found"
                        ));

        // 4. Store the uploaded report
        String filePath =
                fileStorageService.storeReport(file);

        // 5. Create the Notice entity
        Notice notice = new Notice();

        notice.setDescription(request.getDescription());
        notice.setDepartment(department);
        notice.setCreatedBy(user);
        notice.setFilePath(filePath);
        notice.setDate(new Date());
        notice.setType(NoticeType.REPORT);

        // 6. Save the notice
        return noticeRepository.save(notice);
    }


    @Transactional(readOnly = true)
    public List<AdminReportResponse> getBodReports() {

        List<Notice> reports =
                noticeRepository.findByTypeOrderByDateDesc(NoticeType.REPORT);

        return reports.stream()
                .map(report -> new AdminReportResponse(
                        report.getId(),
                        report.getDescription(),
                        report.getDepartment().getName(),
                        report.getCreatedBy().getName(),
                        report.getDate(),
                        report.getFilePath() != null
                                ? "/api/admin/reports/" + report.getId() + "/file"
                                : null
                ))
                .toList();
    }


    @Transactional
    public List<ViewerNoticeResponse> getPublicNotices() {

        List<Notice> notices =
                noticeRepository.findByTypeOrderByDateDesc(NoticeType.NOTICE);

        return notices.stream()
                .map(notice -> new ViewerNoticeResponse(
                        notice.getId(),
                        notice.getDescription(),
                        notice.getDepartment().getName(),
                        notice.getCreatedBy().getName(),
                        notice.getDate(),
                        notice.getFilePath() != null
                                ? "/api/viewers/notices/" + notice.getId() + "/file"
                                : null
                ))
                .toList();
    }

    public Resource getNoticeFile(Long noticeId) {

        Notice notice = noticeRepository.findById(noticeId)
                .orElseThrow(() -> new RuntimeException("Notice not found"));

        if (notice.getType() != NoticeType.NOTICE ||
                notice.getFilePath() == null) {
            throw new RuntimeException("Notice file not found");
        }

        try {
            Path path = Path.of(notice.getFilePath()).normalize();
            Resource resource = new UrlResource(path.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("File not found");
            }

            return resource;

        } catch (MalformedURLException e) {
            throw new RuntimeException("Could not read file", e);
        }
    }
}