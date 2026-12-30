package com.school.backend.features.auth.dto;

import com.school.backend.features.auth.entity.User;
import com.school.backend.features.auth.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class AuthDtos {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank @Email private String email;
        @NotBlank private String password;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegisterRequest {
        @NotBlank @Size(min = 2, max = 120) private String fullName;
        @NotBlank @Email private String email;
        @NotBlank @Size(min = 6, max = 128) private String password;
        private String phone;
        private UserRole role;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateUserRequest {
        @NotBlank @Size(min = 2, max = 120) private String fullName;
        @NotBlank @Email private String email;
        @NotBlank @Size(min = 6, max = 128) private String password;
        private String phone;
        private UserRole role = UserRole.STUDENT;
        private Boolean enabled = true;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateUserRequest {
        private String fullName;
        private String phone;
        private String avatarUrl;
        private UserRole role;
        private Boolean enabled;
        private Boolean accountNonLocked;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangePasswordRequest {
        @NotBlank private String currentPassword;
        @NotBlank @Size(min = 6, max = 128) private String newPassword;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserView {
        private Long id;
        private String fullName;
        private String email;
        private String phone;
        private String avatarUrl;
        private UserRole role;
        private boolean enabled;
        private boolean accountNonLocked;

        public static UserView from(User user) {
            return UserView.builder()
                    .id(user.getId())
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .phone(user.getPhone())
                    .avatarUrl(user.getAvatarUrl())
                    .role(user.getRole())
                    .enabled(user.isEnabled())
                    .accountNonLocked(user.isAccountNonLocked())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthResponse {
        private String accessToken;
        private String tokenType;
        private long expiresInMs;
        private UserView user;
    }
}