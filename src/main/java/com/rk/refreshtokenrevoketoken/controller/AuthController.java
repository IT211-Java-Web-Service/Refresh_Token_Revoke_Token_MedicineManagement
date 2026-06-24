package com.rk.refreshtokenrevoketoken.controller;

import com.rk.refreshtokenrevoketoken.dto.JwtRes;
import com.rk.refreshtokenrevoketoken.dto.LoginRequest;
import com.rk.refreshtokenrevoketoken.dto.MessageResponse;
import com.rk.refreshtokenrevoketoken.dto.RegisterRequest;
import com.rk.refreshtokenrevoketoken.dto.TokenRefreshRequest;
import com.rk.refreshtokenrevoketoken.dto.TokenRefreshResponse;
import com.rk.refreshtokenrevoketoken.security.UserDetailsImpl;
import com.rk.refreshtokenrevoketoken.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok(new MessageResponse("User registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<JwtRes> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<TokenRefreshResponse> refreshToken(@Valid @RequestBody TokenRefreshRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(@AuthenticationPrincipal UserDetailsImpl currentUser) {
        authService.logout(currentUser);
        return ResponseEntity.ok(new MessageResponse("Logout successfully"));
    }
}
