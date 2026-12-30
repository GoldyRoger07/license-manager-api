package com.raikiservices.licensemanager.auth;

import com.raikiservices.licensemanager.auth.dto.*;
import com.raikiservices.licensemanager.common.exception.BusinessException;
import com.raikiservices.licensemanager.common.mail.EmailService;
import com.raikiservices.licensemanager.common.security.JwtService;
import com.raikiservices.licensemanager.user.Role;
import com.raikiservices.licensemanager.user.User;
import com.raikiservices.licensemanager.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserService userService;
    private final EmailService emailService;
    private final GoogleTokenVerifier googleTokenVerifier;
    private final EmailOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * 1. GOOGLE SIGN-IN : Connexion directe sans OTP (email déjà certifié par Google).
     */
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
                        .emailVerified(true)
                        .build()
                );

        if (user.getGoogleId() == null) {
            user.setGoogleId(googleUser.googleId());
        }
        user.setEmailVerified(true);

        user = userService.save(user);
        return buildAuthResponse(user);
    }

    /**
     * 2. INSCRIPTION CLASSIQUE : Crée le compte non vérifié et envoie un OTP à 6 chiffres par email.
     */
    @Transactional
    public Map<String, Object> registerWithOtp(RegisterRequest request) {
        String email = request.email().toLowerCase().trim();
        var existing = userService.findByEmail(email);

        if (existing.isPresent() && existing.get().isEmailVerified()) {
            throw new BusinessException("Un compte vérifié existe déjà avec cet email.", HttpStatus.CONFLICT);
        }

        User user = existing.orElseGet(User::new);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setCompanyName(request.companyName().trim());
        user.setRole(Role.CUSTOMER);
        user.setEmailVerified(false);
        userService.save(user);

        sendOtpToEmail(email,"la création de votre compte");
        return Map.of("otpRequired", true, "email", email, "message", "Un code de vérification a été envoyé à votre adresse email.");
    }

    /**
     * 3. VÉRIFICATION DU CODE OTP : Active le compte et renvoie le JWT de connexion.
     */
    @Transactional
    public AuthResponse verifyOtp(VerifyOtpRequest request) {
        String email = request.email().toLowerCase().trim();
        EmailOtp otp = otpRepository.findTopByEmailAndUsedFalseOrderByIdDesc(email)
                .orElseThrow(() -> new BusinessException("Aucun code en attente pour cet email."));

        if (otp.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessException("Ce code a expiré. Veuillez en demander un nouveau.");
        }
        if (!otp.getCode().equals(request.code().trim())) {
            throw new BusinessException("Code OTP incorrect.");
        }

        otp.setUsed(true);
        otpRepository.save(otp);

        User user = userService.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable."));
        user.setEmailVerified(true);
        user = userService.save(user);

        return buildAuthResponse(user);
    }

    /**
     * 4. CONNEXION CLASSIQUE : Vérifie mot de passe + renvoie un OTP si le compte n'est pas encore vérifié.
     */
    @Transactional
    public Object login(LoginRequest request) {
        String email = request.email().toLowerCase().trim();
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Identifiants incorrects.", HttpStatus.UNAUTHORIZED));

        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException("Identifiants incorrects.", HttpStatus.UNAUTHORIZED);
        }

        if (!user.isEmailVerified()) {
            sendOtpToEmail(email, "la vérification de votre adresse email");
            return Map.of("otpRequired", true, "email", email, "message", "Compte non vérifié. Un nouveau code OTP a été envoyé.");
        }

        return buildAuthResponse(user);
    }

    private void sendOtpToEmail(String email, String purpose) {
    String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        otpRepository.save(EmailOtp.builder()
            .email(email)
            .code(code)
            .expiresAt(Instant.now().plus(10, ChronoUnit.MINUTES))
            .used(false)
            .build());
        emailService.sendOtpCode(email, code, purpose);
    }


    private AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return new AuthResponse(token, userService.toProfileResponse(user));
    }

        /**
     * 5. MOT DE PASSE OUBLIÉ : Envoie un OTP si le compte existe.
     */
    @Transactional
    public Map<String, Object> requestPasswordReset(ForgotPasswordRequest request) {
        String email = request.email().toLowerCase().trim();
        userService.findByEmail(email).ifPresent(user -> sendOtpToEmail(email,"la réinitialisation de votre mot de passe"));

        return Map.of(
                "otpSent", true,
                "email", email,
                "message", "Si un compte correspond à cet email, un code de réinitialisation a été envoyé."
        );
    }

    /**
     * 6. RÉINITIALISATION DU MOT DE PASSE : Vérifie l'OTP et enregistre le nouveau mot de passe.
     */
    @Transactional
    public AuthResponse resetPassword(ResetPasswordRequest request) {
        String email = request.email().toLowerCase().trim();
        EmailOtp otp = otpRepository.findTopByEmailAndUsedFalseOrderByIdDesc(email)
                .orElseThrow(() -> new BusinessException("Aucun code de réinitialisation en attente."));

        if (otp.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessException("Ce code a expiré. Veuillez recommencer.");
        }
        if (!otp.getCode().equals(request.code().trim())) {
            throw new BusinessException("Code OTP incorrect.");
        }

        User user = userService.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable."));

        otp.setUsed(true);
        otpRepository.save(otp);

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setEmailVerified(true); // Si le compte n'était pas encore vérifié, il l'est désormais
        user = userService.save(user);

        return buildAuthResponse(user);
    }

}
