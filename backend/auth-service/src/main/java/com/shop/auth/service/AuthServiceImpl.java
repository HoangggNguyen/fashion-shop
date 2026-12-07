package com.shop.auth.service;

import com.shop.auth.domain.entity.RefreshToken;
import com.shop.auth.domain.entity.User;
import com.shop.auth.domain.enums.Role;
import com.shop.auth.domain.enums.UserStatus;
import com.shop.auth.domain.repository.RefreshTokenRepository;
import com.shop.auth.domain.repository.UserRepository;
import com.shop.auth.dto.AuthResponse;
import com.shop.auth.dto.LoginRequest;
import com.shop.auth.dto.RefreshRequest;
import com.shop.auth.dto.RegisterRequest;
import com.shop.common.exception.BusinessException;
import com.shop.common.exception.ErrorCode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthServiceImpl implements AuthService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long refreshTtlSeconds;

    public AuthServiceImpl(UserRepository users, RefreshTokenRepository refreshTokens,
                       PasswordEncoder passwordEncoder, JwtService jwtService,
                       @Value("${app.jwt.refresh-ttl-seconds:604800}") long refreshTtlSeconds) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTtlSeconds = refreshTtlSeconds;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (users.findByEmailIgnoreCase(email).isPresent()) {
            throw new BusinessException(ErrorCode.EMAIL_EXISTS);
        }
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(Role.CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);
        User saved = users.save(user);
        return issueSession(saved, Instant.now());
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmailIgnoreCase(normalizeEmail(request.email()))
            .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
            .filter(candidate -> candidate.getStatus() == UserStatus.ACTIVE)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));
        return issueSession(user, Instant.now());
    }

    @Override
    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String raw = request.refreshToken();
        RefreshToken token = refreshTokens.findByTokenHashAndRevokedFalse(hash(raw))
            .filter(current -> current.getExpiresAt().isAfter(Instant.now()))
            .orElseThrow(() -> new BusinessException(ErrorCode.TOKEN_INVALID));
        User user = token.getUser();
        if (user.getStatus() != UserStatus.ACTIVE) {
            token.setRevoked(true);
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
        token.setRevoked(true);
        return issueSession(user, Instant.now());
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokens.findByTokenHashAndRevokedFalse(hash(rawRefreshToken))
            .ifPresent(token -> token.setRevoked(true));
    }

    private AuthResponse issueSession(User user, Instant now) {
        byte[] bytes = new byte[48];
        RANDOM.nextBytes(bytes);
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setTokenHash(hash(refresh));
        entity.setExpiresAt(now.plusSeconds(refreshTtlSeconds));
        entity.setRevoked(false);
        refreshTokens.save(entity);
        return new AuthResponse(jwtService.issueAccessToken(user, now), refresh, "Bearer",
            jwtService.accessTtlSeconds(), new AuthResponse.UserSummary(
                user.getId(), user.getEmail(), user.getFullName(), user.getRole().name()));
    }

    private String normalizeEmail(String email) {
        return StringUtils.trimWhitespace(email).toLowerCase(Locale.ROOT);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}
