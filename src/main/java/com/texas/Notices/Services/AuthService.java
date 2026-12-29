package com.texas.Notices.Services;

import com.texas.Notices.DTO.Request.LoginRequest;
import com.texas.Notices.DTO.Response.AuthResponse;
import com.texas.Notices.Security.CustomUserPrincipal;
import com.texas.Notices.Security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        String token = jwtService.generateToken(principal);
        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                principal.id(),
                principal.name(),
                principal.email(),
                principal.role(),
                principal.departmentId(),
                principal.departmentName()
        );
    }
}
