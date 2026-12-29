package com.texas.Notices.Services;

import com.texas.Notices.DTO.Request.CreateUserRequest;
import com.texas.Notices.DTO.Response.NoticeResponse;
import com.texas.Notices.DTO.Response.UserResponse;
import com.texas.Notices.Entities.*;
import com.texas.Notices.Exceptions.BadRequestException;
import com.texas.Notices.Exceptions.ForbiddenException;
import com.texas.Notices.Exceptions.ResourceNotFoundException;
import com.texas.Notices.FileStorage.FileStorageService;
import com.texas.Notices.Repositories.DepartmentRepository;
import com.texas.Notices.Repositories.NoticeRepository;
import com.texas.Notices.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final NoticeRepository noticeRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BadRequestException("Email is already registered");
        }

        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        Users user = new Users();
        user.setName(request.name().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setDepartment(department);
        user.setRole(request.role());

        Users saved = userRepository.save(user);
        return new UserResponse(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getRole(),
                department.getId(),
                department.getName()
        );
    }

    @Transactional
    public NoticeResponse postNotice(
            Long userId,
            String title,
            String description,
            String departmentName,
            LocalDate expiryDate,
            MultipartFile file
    ) {
        if (title == null || title.isBlank()) {
            throw new BadRequestException("Title is required");
        }
        if (departmentName == null || departmentName.isBlank()) {
            throw new BadRequestException("Department name is required");
        }
        if (expiryDate != null && expiryDate.isBefore(LocalDate.now())) {
            throw new BadRequestException("Expiry date cannot be in the past");
        }

        Users admin = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (admin.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only admins can post notices");
        }

        String trimmedDepartment = departmentName.trim();
        Department department = departmentRepository.findByNameIgnoreCase(trimmedDepartment)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + trimmedDepartment));

        String filePath = null;

        if (file != null && !file.isEmpty()) {
            filePath = fileStorageService.storeFile(file);
        }

        Notice notice = new Notice();
        notice.setTitle(title.trim());
        notice.setDescription(
                description != null && !description.isBlank()
                        ? description.trim()
                        : null
        );
        notice.setDepartment(department);
        notice.setCreatedBy(admin);
        notice.setFilePath(filePath);
        notice.setDate(new Date());
        notice.setExpiryDate(expiryDate);
        notice.setType(NoticeType.NOTICE);

        Notice saved = noticeRepository.save(notice);
        return new NoticeResponse(
                saved.getId(),
                saved.getTitle(),
                saved.getDescription(),
                department.getName(),
                admin.getName(),
                saved.getDate(),
                saved.getExpiryDate(),
                saved.getStatus()
        );
    }
}
