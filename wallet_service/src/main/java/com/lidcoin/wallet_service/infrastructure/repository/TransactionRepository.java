package com.lidcoin.wallet_service.infrastructure.repository;

import com.lidcoin.wallet_service.domain.enums.TransactionType;
import com.lidcoin.wallet_service.domain.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionHash(String transactionHash);

    List<Transaction> findByWalletId(Long walletId);

    List<Transaction> findByType(TransactionType type);

    List<Transaction> findByFromAddress(String fromAddress);

    List<Transaction> findByToAddress(String toAddress);

    List<Transaction> findByTimestampBetween(LocalDateTime start, LocalDateTime end);

    List<Transaction> findByWalletIdOrderByTimestampDesc(Long walletId);
}