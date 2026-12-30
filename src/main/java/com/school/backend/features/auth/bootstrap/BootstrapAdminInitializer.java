package com.school.backend.features.auth.bootstrap;

import com.school.backend.features.auth.entity.User;
import com.school.backend.features.auth.entity.UserRole;
import com.school.backend.features.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class BootstrapAdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap-admin.enabled:true}")
    private boolean enabled;

    @Value("${app.bootstrap-admin.email:admin@voithox.com}")
    private String adminEmail;

    @Value("${app.bootstrap-admin.password:Admin@12345}")
    private String adminPassword;

    @Value("${app.bootstrap-admin.full-name:SUPER_ADMIN}")
    private String adminFullName;

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled) {
            log.info("Bootstrap admin creation disabled via app.bootstrap-admin.enabled=false");
            return;
        }
        String normalizedEmail = adminEmail.trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            return;
        }
        User admin = User.builder()
                .fullName(adminFullName)
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .role(UserRole.SUPER_ADMIN)
                .authProvider("LOCAL")
                .enabled(true)
                .accountNonLocked(true)
                .build();
        userRepository.save(admin);
        log.info("Bootstrapped initial SUPER_ADMIN account for {}", normalizedEmail);
    }
}