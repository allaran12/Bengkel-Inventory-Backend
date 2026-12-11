package com.bengkel.inventory.module.auth.service;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.auth.dto.LoginRequest;
import com.bengkel.inventory.module.auth.dto.LoginResponse;
import com.bengkel.inventory.module.user.entity.User;
import com.bengkel.inventory.module.user.repository.UserRepository;
import com.bengkel.inventory.security.CurrentUserProvider;
import com.bengkel.inventory.security.JwtTokenProvider;
import com.bengkel.inventory.security.TokenBlacklist;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import java.time.Instant;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final JwtTokenProvider tokenProvider;
    private final TokenBlacklist tokenBlacklist;
    private final CurrentUserProvider currentUserProvider;

    public AuthServiceImpl(AuthenticationManager authenticationManager, UserRepository userRepository,
            AuditLogService auditLogService, JwtTokenProvider tokenProvider, TokenBlacklist tokenBlacklist,
            CurrentUserProvider currentUserProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.tokenProvider = tokenProvider;
        this.tokenBlacklist = tokenBlacklist;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username()).orElse(null);
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    request.username(), request.password()));
        } catch (AuthenticationException exception) {
            auditLogService.recordLoginFailed(user, request.username());
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
        if (user == null) {
            auditLogService.recordLoginFailed(null, request.username());
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
        auditLogService.recordLoginSucceeded(user);
        String token = tokenProvider.createToken(user);
        return new LoginResponse(token, "Bearer", tokenProvider.getExpirationSeconds(),
                user.getUsername(), user.getRole().getNamaRole());
    }

    @Override
    @Transactional
    public void logout(String token) {
        Jws<Claims> claims = tokenProvider.parse(token);
        Claims payload = claims.getPayload();
        tokenBlacklist.blacklist(payload.getId(), payload.getExpiration().toInstant());
        auditLogService.recordLogout(currentUserProvider.getCurrentUser());
    }
}
