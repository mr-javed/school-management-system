package com.school.backend.features.auth.service.impl;

import com.school.backend.common.audit.AuditLogService;
import com.school.backend.common.dto.PageResponse;
import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.common.exception.DuplicateResourceException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.common.exception.UnauthorizedException;
import com.school.backend.features.auth.dto.AuthDtos.AuthResponse;
import com.school.backend.features.auth.dto.AuthDtos.ChangePasswordRequest;
import com.school.backend.features.auth.dto.AuthDtos.CreateUserRequest;
import com.school.backend.features.auth.dto.AuthDtos.LoginRequest;
import com.school.backend.features.auth.dto.AuthDtos.RegisterRequest;
import com.school.backend.features.auth.dto.AuthDtos.UpdateUserRequest;
import com.school.backend.features.auth.dto.AuthDtos.UserView;
import com.school.backend.features.auth.entity.User;
import com.school.backend.features.auth.entity.UserRole;
import com.school.backend.features.auth.repository.UserRepository;
import com.school.backend.features.auth.security.JwtProvider;
import com.school.backend.features.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository
                .findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.isEnabled() || !user.isAccountNonLocked()) {
            throw new UnauthorizedException("Account is disabled or locked");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        JwtProvider.IssuedToken issued = jwtProvider.generateToken(user);
        auditLogService.record("LOGIN", "User", String.valueOf(user.getId()), "User logged in", null);

        return AuthResponse.builder()
                .accessToken(issued.token())
                .tokenType("Bearer")
                .expiresInMs(issued.expiresInMs())
                .user(UserView.from(user))
                .build();
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email is already registered: " + normalizedEmail);
        }

        UserRole requestedRole = request.getRole() != null ? request.getRole() : UserRole.STUDENT;
        if (requestedRole == UserRole.SUPER_ADMIN || requestedRole == UserRole.ADMIN) {
            requestedRole = UserRole.STUDENT;
        }

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(requestedRole)
                .authProvider("LOCAL")
                .enabled(true)
                .accountNonLocked(true)
                .build();

        User saved = userRepository.save(user);
        JwtProvider.IssuedToken issued = jwtProvider.generateToken(saved);
        auditLogService.record(
                "REGISTER", "User", String.valueOf(saved.getId()), "Registered role " + saved.getRole(), null);

        return AuthResponse.builder()
                .accessToken(issued.token())
                .tokenType("Bearer")
                .expiresInMs(issued.expiresInMs())
                .user(UserView.from(saved))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserView currentUser(String email) {
        User user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return UserView.from(user);
    }

    @Override
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        auditLogService.record("PASSWORD_CHANGE", "User", String.valueOf(user.getId()), "Changed password", null);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserView> listUsers(String search, UserRole role, Pageable pageable) {
        Page<User> page;
        if (role != null) {
            page = userRepository.findByRole(role, pageable);
        } else if (search != null && !search.isBlank()) {
            page = userRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                    search.trim(), search.trim(), pageable);
        } else {
            page = userRepository.findAll(pageable);
        }
        return PageResponse.from(page.map(UserView::from));
    }

    @Override
    @Transactional
    public UserView createUser(CreateUserRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email already exists: " + normalizedEmail);
        }

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(request.getRole() != null ? request.getRole() : UserRole.STUDENT)
                .authProvider("LOCAL")
                .enabled(request.getEnabled() != null ? request.getEnabled() : true)
                .accountNonLocked(true)
                .build();

        User saved = userRepository.save(user);
        auditLogService.record(
                "USER_CREATE", "User", String.valueOf(saved.getId()), "Created user " + saved.getEmail(), null);
        return UserView.from(saved);
    }

    @Override
    @Transactional
    public UserView updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        if (request.getEnabled() != null) {
            user.setEnabled(request.getEnabled());
        }
        if (request.getAccountNonLocked() != null) {
            user.setAccountNonLocked(request.getAccountNonLocked());
        }

        User saved = userRepository.save(user);
        auditLogService.record(
                "USER_UPDATE", "User", String.valueOf(saved.getId()), "Updated user " + saved.getEmail(), null);
        return UserView.from(saved);
    }

    @Override
    @Transactional
    public void resetPassword(Long id, String rawNewPassword) {
        User user = userRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
        user.setPasswordHash(passwordEncoder.encode(rawNewPassword));
        userRepository.save(user);
        auditLogService.record(
                "PASSWORD_RESET", "User", String.valueOf(user.getId()), "Admin reset password", null);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
        userRepository.delete(user);
        auditLogService.record("USER_DELETE", "User", String.valueOf(id), "Deleted user " + user.getEmail(), null);
    }
}