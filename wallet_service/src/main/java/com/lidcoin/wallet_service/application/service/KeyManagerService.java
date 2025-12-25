package com.lidcoin.wallet_service.application.service;

import com.lidcoin.wallet_service.domain.model.PrivateKey;
import com.lidcoin.wallet_service.domain.model.Wallet;
import com.lidcoin.wallet_service.domain.model.KeyMetadata;
import com.lidcoin.wallet_service.infrastructure.repository.PrivateKeyRepository;
import com.lidcoin.wallet_service.infrastructure.repository.WalletRepository;
import com.lidcoin.wallet_service.infrastructure.repository.KeyMetadataRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class KeyManagerService {

    private final PrivateKeyRepository privateKeyRepository;
    private final WalletRepository walletRepository;
    private final KeyMetadataRepository keyMetadataRepository;
    private final EncryptionServiceImpl encryptionService;
    private final AuditLoggerService auditLoggerService;

    public KeyManagerService(PrivateKeyRepository privateKeyRepository,
                             WalletRepository walletRepository,
                             KeyMetadataRepository keyMetadataRepository,
                             EncryptionServiceImpl encryptionService,
                             AuditLoggerService auditLoggerService) {
        this.privateKeyRepository = privateKeyRepository;
        this.walletRepository = walletRepository;
        this.keyMetadataRepository = keyMetadataRepository;
        this.encryptionService = encryptionService;
        this.auditLoggerService = auditLoggerService;
    }

    public PrivateKey generatePrivateKey(String walletAddress, String password) {
        Wallet wallet = walletRepository.findByAddress(walletAddress)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        String rawKey = encryptionService.generateRandomKey();
        String encryptedKey = encryptionService.encrypt(rawKey, password);
        String keyHash = UUID.randomUUID().toString();

        PrivateKey privateKey = new PrivateKey(keyHash, encryptedKey, wallet);
        privateKey = privateKeyRepository.save(privateKey);

        KeyMetadata metadata = new KeyMetadata(keyHash, LocalDateTime.now().plusYears(1));
        keyMetadataRepository.save(metadata);

        auditLoggerService.logEvent(wallet.getId().toString(), "GENERATE_KEY",
                "Private key generated for wallet: " + walletAddress);

        return privateKey;
    }

    public String getPrivateKey(String keyHash, String password) {
        PrivateKey privateKey = privateKeyRepository.findByKeyHash(keyHash)
                .orElseThrow(() -> new IllegalArgumentException("Private key not found"));

        if (!privateKey.isActive()) {
            throw new IllegalStateException("Private key is not active");
        }

        KeyMetadata metadata = keyMetadataRepository.findByKeyId(keyHash)
                .orElseThrow(() -> new IllegalArgumentException("Key metadata not found"));

        metadata.checkExpiration();
        if (metadata.isExpired()) {
            throw new IllegalStateException("Private key has expired");
        }

        return encryptionService.decrypt(privateKey.getEncryptedKey(), password);
    }

    public void rotatePrivateKey(String oldKeyHash, String walletAddress, String password) {
        PrivateKey oldKey = privateKeyRepository.findByKeyHash(oldKeyHash)
                .orElseThrow(() -> new IllegalArgumentException("Old private key not found"));

        oldKey.deactivate();
        privateKeyRepository.save(oldKey);

        generatePrivateKey(walletAddress, password);

        auditLoggerService.logEvent(oldKey.getWallet().getId().toString(), "ROTATE_KEY",
                "Private key rotated for wallet: " + walletAddress);
    }

    public List<PrivateKey> getActiveKeys(Long walletId) {
        return privateKeyRepository.findByWalletIdAndIsActive(walletId, true);
    }

    public void validateKeyExpiration(String keyHash) {
        KeyMetadata metadata = keyMetadataRepository.findByKeyId(keyHash)
                .orElseThrow(() -> new IllegalArgumentException("Key metadata not found"));

        metadata.checkExpiration();
        keyMetadataRepository.save(metadata);
    }
}