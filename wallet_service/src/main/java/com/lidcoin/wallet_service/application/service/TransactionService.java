package com.lidcoin.wallet_service.application.service;

import com.lidcoin.wallet_service.application.dto.TransactionDTO;
import com.lidcoin.wallet_service.application.dto.TransferRequest;
import com.lidcoin.wallet_service.domain.enums.TransactionType;
import com.lidcoin.wallet_service.domain.model.Transaction;
import com.lidcoin.wallet_service.domain.model.Wallet;
import com.lidcoin.wallet_service.infrastructure.repository.TransactionRepository;
import com.lidcoin.wallet_service.infrastructure.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final AuditLoggerService auditLoggerService;

    public TransactionService(TransactionRepository transactionRepository,
                              WalletRepository walletRepository,
                              AuditLoggerService auditLoggerService) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
        this.auditLoggerService = auditLoggerService;
    }

    public TransactionDTO createTransaction(String fromAddress, String toAddress,
                                            BigDecimal amount, TransactionType type,
                                            String description) {
        Wallet fromWallet = walletRepository.findByAddress(fromAddress)
                .orElseThrow(() -> new IllegalArgumentException("From wallet not found"));

        if (fromWallet.isLocked()) {
            throw new IllegalStateException("Wallet is locked");
        }

        String txHash = generateTransactionHash();
        Transaction transaction = new Transaction(txHash, type, amount, fromAddress, toAddress, fromWallet);
        transaction.setDescription(description);
        transaction = transactionRepository.save(transaction);

        auditLoggerService.logEvent(transaction.getId().toString(), "CREATE_TRANSACTION",
                "Transaction created: " + txHash);

        return convertToDTO(transaction);
    }

    public TransactionDTO transfer(TransferRequest request) {
        Wallet fromWallet = walletRepository.findByAddress(request.getFromAddress())
                .orElseThrow(() -> new IllegalArgumentException("From wallet not found"));

        Wallet toWallet = walletRepository.findByAddress(request.getToAddress())
                .orElseThrow(() -> new IllegalArgumentException("To wallet not found"));

        if (fromWallet.isLocked() || toWallet.isLocked()) {
            throw new IllegalStateException("One or both wallets are locked");
        }

        fromWallet.withdraw(request.getAmount());
        toWallet.deposit(request.getAmount());

        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);

        return createTransaction(request.getFromAddress(), request.getToAddress(),
                request.getAmount(), TransactionType.TRANSFER,
                request.getDescription());
    }

    public TransactionDTO deposit(String address, BigDecimal amount, String description) {
        Wallet wallet = walletRepository.findByAddress(address)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        if (wallet.isLocked()) {
            throw new IllegalStateException("Wallet is locked");
        }

        wallet.deposit(amount);
        walletRepository.save(wallet);

        return createTransaction("SYSTEM", address, amount, TransactionType.DEPOSIT, description);
    }

    public TransactionDTO withdraw(String address, BigDecimal amount, String description) {
        Wallet wallet = walletRepository.findByAddress(address)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        if (wallet.isLocked()) {
            throw new IllegalStateException("Wallet is locked");
        }

        wallet.withdraw(amount);
        walletRepository.save(wallet);

        return createTransaction(address, "SYSTEM", amount, TransactionType.WITHDRAWAL, description);
    }

    public List<TransactionDTO> getTransactionsByWalletId(Long walletId) {
        return transactionRepository.findByWalletIdOrderByTimestampDesc(walletId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public TransactionDTO getTransactionByHash(String hash) {
        Transaction transaction = transactionRepository.findByTransactionHash(hash)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        return convertToDTO(transaction);
    }

    public List<TransactionDTO> getTransactionsByTimeRange(LocalDateTime start, LocalDateTime end) {
        return transactionRepository.findByTimestampBetween(start, end).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private String generateTransactionHash() {
        return "0x" + UUID.randomUUID().toString().replace("-", "") +
                UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    private TransactionDTO convertToDTO(Transaction transaction) {
        return new TransactionDTO(
                transaction.getId(),
                transaction.getTransactionHash(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getFromAddress(),
                transaction.getToAddress(),
                transaction.getTimestamp(),
                transaction.getDescription()
        );
    }
}