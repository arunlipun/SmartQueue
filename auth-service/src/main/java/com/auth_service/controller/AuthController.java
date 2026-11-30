package com.auth_service.controller;


import com.auth_service.dto.AuthResponse;
import com.auth_service.dto.LoginRequest;
import com.auth_service.dto.RegisterRequest;
import com.auth_service.dto.TokenRefreshRequest;
import com.auth_service.entity.Role;
import com.auth_service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // 1. Public Registration (Koi bhi register kar sakta hai, role by default ROLE_USER hoga)
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        // Humne AuthService mein defaultRole pass kiya hai
        return ResponseEntity.ok(authService.register(request, Role.ROLE_USER));
    }

    // 2. Admin Registration (Sirf ADMIN hi naya user bana sakta hai, aur koi bhi role de sakta hai)
    @PostMapping("/admin/register")
    @PreAuthorize("hasRole('ADMIN')") // Ye check karega ki token mein ROLE_ADMIN hai ya nahi
    public ResponseEntity<String> adminRegister(@Valid @RequestBody RegisterRequest request) {
        // Agar request mein role aaya hai toh wo use hoga, warna exception
        return ResponseEntity.ok(authService.register(request, null));
    }

    // 3. Login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // 4. Refresh Token (Naya Access Token lene ke liye)
    @PostMapping("/refresh-token")
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody TokenRefreshRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    // 5. Logout (Refresh token DB se delete ho jayega)
    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        return ResponseEntity.ok(authService.logout());
    }
}
