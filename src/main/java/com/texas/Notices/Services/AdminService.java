package com.texas.Notices.Services;

import com.texas.Notices.Entities.*;
import com.texas.Notices.FileStorage.FileStorageService;
import com.texas.Notices.Repositories.DepartmentRepository;
import com.texas.Notices.Repositories.NoticeRepository;
import com.texas.Notices.Repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.Date;

@Service
public class AdminService {
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final NoticeRepository noticeRepository;

    // Constructor injection
    public AdminService(
            FileStorageService fileStorageService,
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            NoticeRepository noticeRepository
    ) {
        this.fileStorageService = fileStorageService;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.noticeRepository = noticeRepository;
    }

    @Transactional
    public Notice postNotice(
            Long userId,
            String description,
            Long departmentId,
            MultipartFile file
    ) {
        Users admin = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (admin.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only admins can post notices");
        }

        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        String filePath = null;

        if (file != null && !file.isEmpty()) {
            filePath = fileStorageService.storeReport(file);
        }

        Notice notice = new Notice();
        notice.setDescription(description);
        notice.setDepartment(department);
        notice.setCreatedBy(admin);
        notice.setFilePath(filePath);
        notice.setDate(new Date());
        notice.setType(NoticeType.NOTICE);

        return noticeRepository.save(notice);
    }


    public Resource getReportFile(Long reportId) {

        Notice report = noticeRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        if (report.getType() != NoticeType.REPORT ||
                report.getFilePath() == null) {
            throw new RuntimeException("Report file not found");
        }

        try {
            Path path = Path.of(report.getFilePath()).normalize();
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
