package com.lidcoin.wallet_service.infrastructure.repository;

import com.lidcoin.wallet_service.domain.model.PrivateKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrivateKeyRepository extends JpaRepository<PrivateKey, Long> {

    Optional<PrivateKey> findByKeyHash(String keyHash);

    List<PrivateKey> findByWalletId(Long walletId);

    List<PrivateKey> findByIsActive(boolean isActive);

    List<PrivateKey> findByWalletIdAndIsActive(Long walletId, boolean isActive);
}