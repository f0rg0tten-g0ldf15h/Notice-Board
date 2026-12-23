package com.texas.Notices.Services;

import com.texas.Notices.DTO.Request.CreateReportRequest;
import com.texas.Notices.Entities.*;
import com.texas.Notices.FileStorage.FileStorageService;
import com.texas.Notices.Repositories.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;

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
}