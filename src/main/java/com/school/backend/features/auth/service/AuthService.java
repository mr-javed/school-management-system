package com.school.backend.features.auth.service;

import com.school.backend.common.dto.PageResponse;
import com.school.backend.features.auth.dto.AuthDtos.AuthResponse;
import com.school.backend.features.auth.dto.AuthDtos.ChangePasswordRequest;
import com.school.backend.features.auth.dto.AuthDtos.CreateUserRequest;
import com.school.backend.features.auth.dto.AuthDtos.LoginRequest;
import com.school.backend.features.auth.dto.AuthDtos.RegisterRequest;
import com.school.backend.features.auth.dto.AuthDtos.UpdateUserRequest;
import com.school.backend.features.auth.dto.AuthDtos.UserView;
import com.school.backend.features.auth.entity.UserRole;
import org.springframework.data.domain.Pageable;

public interface AuthService {

    AuthResponse login(LoginRequest request);

    AuthResponse register(RegisterRequest request);

    UserView currentUser(String email);

    void changePassword(String email, ChangePasswordRequest request);

    PageResponse<UserView> listUsers(String search, UserRole role, Pageable pageable);

    UserView createUser(CreateUserRequest request);

    UserView updateUser(Long id, UpdateUserRequest request);

    void resetPassword(Long id, String rawNewPassword);

    void deleteUser(Long id);
}