package com.rk.refreshtokenrevoketoken.service;

import com.rk.refreshtokenrevoketoken.dto.JwtRes;
import com.rk.refreshtokenrevoketoken.dto.LoginRequest;
import com.rk.refreshtokenrevoketoken.dto.RegisterRequest;
import com.rk.refreshtokenrevoketoken.dto.TokenRefreshRequest;
import com.rk.refreshtokenrevoketoken.dto.TokenRefreshResponse;
import com.rk.refreshtokenrevoketoken.entity.RefreshToken;
import com.rk.refreshtokenrevoketoken.entity.Role;
import com.rk.refreshtokenrevoketoken.entity.User;
import com.rk.refreshtokenrevoketoken.exception.TokenRefreshException;
import com.rk.refreshtokenrevoketoken.repository.UserRepository;
import com.rk.refreshtokenrevoketoken.security.JwtTokenProvider;
import com.rk.refreshtokenrevoketoken.security.UserDetailsImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider,
            RefreshTokenService refreshTokenService, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenService = refreshTokenService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username is already taken");
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);

        return userRepository.save(user);
    }

    @Transactional
    public JwtRes login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String accessToken = jwtTokenProvider.generateToken(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return new JwtRes(user.getFullName(), accessToken, refreshToken.getToken(), user.getRole().name());
    }

    @Transactional
    public TokenRefreshResponse refreshToken(TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> new TokenRefreshResponse(
                        jwtTokenProvider.generateTokenFromUsername(user.getUsername()),
                        requestRefreshToken))
                .orElseThrow(() -> new TokenRefreshException(requestRefreshToken, "token is not in database"));
    }

    @Transactional
    public void logout(UserDetailsImpl currentUser) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        refreshTokenService.deleteByUser(user);
        SecurityContextHolder.clearContext();
    }
}
