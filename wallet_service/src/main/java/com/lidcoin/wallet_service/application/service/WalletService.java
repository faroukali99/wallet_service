package com.lidcoin.wallet_service.application.service;

import com.lidcoin.wallet_service.application.dto.CreateWalletRequest;
import com.lidcoin.wallet_service.application.dto.WalletDTO;
import com.lidcoin.wallet_service.domain.model.Wallet;
import com.lidcoin.wallet_service.infrastructure.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class WalletService {

    private final WalletRepository walletRepository;
    private final AuditLoggerService auditLoggerService;

    public WalletService(WalletRepository walletRepository, AuditLoggerService auditLoggerService) {
        this.walletRepository = walletRepository;
        this.auditLoggerService = auditLoggerService;
    }

    public WalletDTO createWallet(CreateWalletRequest request) {
        String address = request.getAddress() != null ?
                request.getAddress() :
                generateWalletAddress();

        if (walletRepository.existsByAddress(address)) {
            throw new IllegalArgumentException("Wallet address already exists");
        }

        Wallet wallet = new Wallet(address, request.getUserId());
        wallet = walletRepository.save(wallet);

        auditLoggerService.logEvent(wallet.getId().toString(), "CREATE_WALLET",
                "Wallet created for user: " + request.getUserId());

        return convertToDTO(wallet);
    }

    public WalletDTO getWalletByAddress(String address) {
        Wallet wallet = walletRepository.findByAddress(address)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));
        return convertToDTO(wallet);
    }

    public List<WalletDTO> getWalletsByUserId(String userId) {
        return walletRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public WalletDTO getWalletById(Long id) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));
        return convertToDTO(wallet);
    }

    public void lockWallet(String address) {
        Wallet wallet = walletRepository.findByAddress(address)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));
        wallet.lock();
        walletRepository.save(wallet);

        auditLoggerService.logEvent(wallet.getId().toString(), "LOCK_WALLET",
                "Wallet locked: " + address);
    }

    public void unlockWallet(String address) {
        Wallet wallet = walletRepository.findByAddress(address)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));
        wallet.unlock();
        walletRepository.save(wallet);

        auditLoggerService.logEvent(wallet.getId().toString(), "UNLOCK_WALLET",
                "Wallet unlocked: " + address);
    }

    public BigDecimal getBalance(String address) {
        Wallet wallet = walletRepository.findByAddress(address)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));
        return wallet.getBalance();
    }

    private String generateWalletAddress() {
        return "0x" + UUID.randomUUID().toString().replace("-", "");
    }

    private WalletDTO convertToDTO(Wallet wallet) {
        return new WalletDTO(
                wallet.getId(),
                wallet.getAddress(),
                wallet.getBalance(),
                wallet.getUserId(),
                wallet.isLocked()
        );
    }
}