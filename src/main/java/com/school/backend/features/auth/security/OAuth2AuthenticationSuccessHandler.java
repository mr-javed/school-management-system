package com.school.backend.features.auth.security;

import com.school.backend.features.auth.entity.User;
import com.school.backend.features.auth.entity.UserRole;
import com.school.backend.features.auth.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Value("${app.frontend.oauth2-redirect-url:http://localhost:3000/oauth2/callback}")
    private String redirectUrl;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        if (oAuth2User == null) {
            response.sendRedirect(redirectUrl + "?error=missing_principal");
            return;
        }

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String picture = oAuth2User.getAttribute("picture");

        if (email == null || email.isBlank()) {
            response.sendRedirect(redirectUrl + "?error=missing_email");
            return;
        }

        String normalizedEmail = email.trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail).orElseGet(() -> userRepository.save(
                User.builder()
                        .email(normalizedEmail)
                        .fullName(name != null && !name.isBlank() ? name : normalizedEmail.split("@")[0])
                        .passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                        .role(UserRole.STUDENT)
                        .avatarUrl(picture)
                        .authProvider("GOOGLE")
                        .enabled(true)
                        .accountNonLocked(true)
                        .build()));

        if (picture != null
                && !picture.isBlank()
                && (user.getAvatarUrl() == null || user.getAvatarUrl().isBlank())) {
            user.setAvatarUrl(picture);
            userRepository.save(user);
        }

        JwtProvider.IssuedToken issued = jwtProvider.generateToken(user);
        String targetUrl = UriComponentsBuilder.fromUriString(redirectUrl)
                .queryParam("token", issued.token())
                .queryParam("expiresInMs", issued.expiresInMs())
                .build()
                .encode(StandardCharsets.UTF_8)
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}