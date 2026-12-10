package com.auth_service.service;



import com.auth_service.dto.*;
import com.auth_service.entity.RefreshToken;
import com.auth_service.entity.Role;
import com.auth_service.entity.User;
import com.auth_service.exception.TokenRefreshException;
import com.auth_service.repository.RefreshTokenRepository;
import com.auth_service.repository.UserRepository;
import com.auth_service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    // ==========================================
    // 1. REGISTER (User Creation)
    // ==========================================
    public String register(RegisterRequest request, Role defaultRole) {
        // Check karo username pehle se hai kya
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }

        // Role set karo (Agar admin bana raha hai toh request se, warna default USER)
        Role finalRole = (request.getRole() != null && defaultRole == null) ? request.getRole() : defaultRole;

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword())) // Password hash kiya
                .role(finalRole != null ? finalRole : Role.ROLE_USER)
                .build();

        userRepository.save(user);
        return "User registered successfully as " + user.getRole().name();
    }

    // ==========================================
    // 2. LOGIN
    // ==========================================
    public AuthResponse login(LoginRequest request) {
        // AuthenticationManager khud password check karega (BCrypt se)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = (User) authentication.getPrincipal();

        // Access aur Refresh token generate karo
        String accessToken = jwtService.generateAccessToken(user.getUsername(), user.getRole().name(),user.getId());
        String refreshToken = createRefreshToken(user).getToken();

        return new AuthResponse(accessToken, refreshToken, user.getUsername(), user.getRole().name());
    }

    // ==========================================
    // 3. REFRESH TOKEN (Naya Access Token lene ke liye)
    // ==========================================
    public AuthResponse refreshToken(TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        // DB se token dhoondo
        return refreshTokenRepository.findByToken(requestRefreshToken)
                .map(this::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    // Naya access token banao
                    String token = jwtService.generateAccessToken(user.getUsername(), user.getRole().name(),user.getId());
                    return new AuthResponse(token, requestRefreshToken, user.getUsername(), user.getRole().name());
                })
                .orElseThrow(() -> new TokenRefreshException(requestRefreshToken, "Refresh token is not in database!"));
    }

    // ==========================================
    // 4. LOGOUT
    // ==========================================
    @Transactional
    public String logout() {
        // Current logged-in user nikaalo
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();

            // DB se user ke saare refresh tokens delete kar do.

            refreshTokenRepository.deleteByUser(user);

            //current req se access token nikalo
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if(attributes != null) {
                String authHeader=attributes.getRequest().getHeader("Authorization");
                if(authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    jwtService.blacklistToken(token);
                }
            }


            SecurityContextHolder.clearContext();
        }
        return "Logged out successfully . Token Invalidated";
    }

    // ==========================================
    // Helper Methods (Refresh Token DB mein save karna)
    // ==========================================
    private RefreshToken createRefreshToken(User user) {
        // Purane token delete karo agar hain toh
        refreshTokenRepository.deleteByUser(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString()) // Random unique string
                .expiryDate(Instant.now().plusMillis(604800000)) // 7 din
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    private RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            throw new TokenRefreshException(token.getToken(), "Refresh token was expired. Please make a new signin request");
        }
        return token;
    }
}
