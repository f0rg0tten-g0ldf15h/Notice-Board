package com.texas.Notices.Configs;

import com.texas.Notices.Entities.Department;
import com.texas.Notices.Entities.Role;
import com.texas.Notices.Entities.Users;
import com.texas.Notices.Repositories.DepartmentRepository;
import com.texas.Notices.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrapRunner implements ApplicationRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.bootstrap.name:admin}")
    private String adminName;

    @Value("${admin.bootstrap.email:}")
    private String adminEmail;

    @Value("${admin.bootstrap.password:}")
    private String adminPassword;

    @Value("${admin.bootstrap.department:Administration}")
    private String defaultDepartmentName;

    @Override
    public void run(ApplicationArguments args) {
        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            return;
        }

        Department department = departmentRepository.findAll().stream()
                .findFirst()
                .orElseGet(() -> {
                    Department created = new Department();
                    created.setName(defaultDepartmentName);
                    return departmentRepository.save(created);
                });

        Users admin = new Users();
        admin.setName(adminName.trim());
        admin.setEmail(normalizedEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setDepartment(department);
        admin.setRole(Role.ADMIN);

        userRepository.save(admin);
        log.info("Bootstrapped admin account '{}' ({})", admin.getName(), admin.getEmail());
    }
}
