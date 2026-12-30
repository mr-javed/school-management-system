package com.school.backend.common.web;

import com.school.backend.common.dto.ApiResponse;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/support")
public class AuthSupportController {

    @GetMapping("/session")
    public ApiResponse<Map<String, Object>> sessionInfo(Authentication authentication) {
        boolean authenticated = authentication != null && authentication.isAuthenticated();
        String principal = authenticated ? authentication.getName() : "anonymous";
        return ApiResponse.ok(
                Map.of(
                        "authenticated", authenticated,
                        "principal", principal,
                        "authorities",
                        authenticated
                                ? authentication.getAuthorities().stream()
                                        .map(a -> a.getAuthority())
                                        .toList()
                                : List.of()));
    }
}
