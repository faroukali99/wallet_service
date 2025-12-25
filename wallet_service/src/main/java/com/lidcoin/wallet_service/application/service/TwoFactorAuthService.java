package com.lidcoin.wallet_service.application.service;

import com.lidcoin.wallet_service.domain.model.TwoFactorAuth;
import com.lidcoin.wallet_service.infrastructure.repository.TwoFactorAuthRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;

@Service
@Transactional
public class TwoFactorAuthService {

    private final TwoFactorAuthRepository twoFactorAuthRepository;
    private final AuditLoggerService auditLoggerService;

    public TwoFactorAuthService(TwoFactorAuthRepository twoFactorAuthRepository,
                                AuditLoggerService auditLoggerService) {
        this.twoFactorAuthRepository = twoFactorAuthRepository;
        this.auditLoggerService = auditLoggerService;
    }

    public TwoFactorAuth enable2FA(String userId) {
        TwoFactorAuth twoFactorAuth = twoFactorAuthRepository.findByUserId(userId)
                .orElse(new TwoFactorAuth(userId, generateSecretKey()));

        twoFactorAuth.enable();
        twoFactorAuth = twoFactorAuthRepository.save(twoFactorAuth);

        auditLoggerService.logEvent(userId, "ENABLE_2FA", "Two-factor authentication enabled");

        return twoFactorAuth;
    }

    public void disable2FA(String userId) {
        TwoFactorAuth twoFactorAuth = twoFactorAuthRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("2FA not configured for user"));

        twoFactorAuth.disable();
        twoFactorAuthRepository.save(twoFactorAuth);

        auditLoggerService.logEvent(userId, "DISABLE_2FA", "Two-factor authentication disabled");
    }

    public boolean verify2FACode(String userId, String code) {
        TwoFactorAuth twoFactorAuth = twoFactorAuthRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("2FA not configured for user"));

        if (!twoFactorAuth.isEnabled()) {
            throw new IllegalStateException("2FA is not enabled");
        }

        // Simple verification logic - in production, use TOTP algorithm
        boolean isValid = verifyTOTP(twoFactorAuth.getSecretKey(), code);

        auditLoggerService.logEvent(userId, "VERIFY_2FA",
                "2FA verification " + (isValid ? "successful" : "failed"));

        return isValid;
    }

    public String getSecretKey(String userId) {
        TwoFactorAuth twoFactorAuth = twoFactorAuthRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("2FA not configured for user"));
        return twoFactorAuth.getSecretKey();
    }

    private String generateSecretKey() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[20];
        random.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private boolean verifyTOTP(String secretKey, String code) {
        // Simplified verification - in production, implement proper TOTP algorithm
        // This is a placeholder for demonstration
        return code != null && code.length() == 6 && code.matches("\\d{6}");
    }
}
