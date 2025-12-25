package com.lidcoin.wallet_service.infrastructure.repository;

import com.lidcoin.wallet_service.domain.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByAddress(String address);

    List<Wallet> findByUserId(String userId);

    boolean existsByAddress(String address);

    List<Wallet> findByIsLocked(boolean isLocked);
}