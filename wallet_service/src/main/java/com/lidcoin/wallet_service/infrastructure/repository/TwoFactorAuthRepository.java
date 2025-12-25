package com.lidcoin.wallet_service.infrastructure.repository;

import com.lidcoin.wallet_service.domain.model.TwoFactorAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TwoFactorAuthRepository extends JpaRepository<TwoFactorAuth, Long> {

    Optional<TwoFactorAuth> findByUserId(String userId);

    List<TwoFactorAuth> findByIsEnabled(boolean isEnabled);

    boolean existsByUserId(String userId);
}