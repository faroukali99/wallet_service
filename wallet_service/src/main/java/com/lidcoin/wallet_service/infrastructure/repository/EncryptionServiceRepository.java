package com.lidcoin.wallet_service.infrastructure.repository;

import com.lidcoin.wallet_service.domain.model.EncryptionService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EncryptionServiceRepository extends JpaRepository<EncryptionService, Long> {

    List<EncryptionService> findByAlgorithm(String algorithm);

    List<EncryptionService> findByKeySize(int keySize);
}
