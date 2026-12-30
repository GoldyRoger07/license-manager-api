package com.raikiservices.licensemanager.auth;

import com.raikiservices.licensemanager.auth.dto.*;
import com.raikiservices.licensemanager.common.exception.BusinessException;
import com.raikiservices.licensemanager.common.security.JwtService;
import com.raikiservices.licensemanager.user.Role;
import com.raikiservices.licensemanager.user.User;
import com.raikiservices.licensemanager.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final GoogleTokenVerifier googleTokenVerifier;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse authenticateWithGoogle(GoogleAuthRequest request) {
        var googleUser = googleTokenVerifier.verify(request.idToken());

        User user = userService.findByGoogleId(googleUser.googleId())
                .or(() -> userService.findByEmail(googleUser.email()))
                .orElseGet(() -> User.builder()
                        .email(googleUser.email())
                        .googleId(googleUser.googleId())
                        .companyName(request.companyName() != null && !request.companyName().isBlank()
                                ? request.companyName()
                                : googleUser.fullName())
                        .role(Role.CUSTOMER)
                        .build()
                );

        // Si le compte existait via email classique, on associe le googleId
        if (user.getGoogleId() == null) {
            user.setGoogleId(googleUser.googleId());
        }

        user = userService.save(user);
        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().toLowerCase().trim();
        if (userService.findByEmail(normalizedEmail).isPresent()) {
            throw new BusinessException("Un compte existe déjà avec cet email.", HttpStatus.CONFLICT);
        }

        User user = User.builder()
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.password()))
                .companyName(request.companyName().trim())
                .role(Role.CUSTOMER)
                .build();

        user = userService.save(user);
        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().toLowerCase().trim();
        User user = userService.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BusinessException("Identifiants incorrects.", HttpStatus.UNAUTHORIZED));

        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException("Identifiants incorrects.", HttpStatus.UNAUTHORIZED);
        }

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return new AuthResponse(token, userService.toProfileResponse(user));
    }
}
