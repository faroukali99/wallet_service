package com.lidcoin.wallet_service.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "encryption_services")
public class EncryptionService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String algorithm;

    @NotNull
    @Column(nullable = false)
    private int keySize;

    @NotBlank
    @Column(nullable = false)
    private String iv;

    @NotBlank
    @Column(nullable = false)
    private String salt;

    // Constructors
    public EncryptionService() {}

    public EncryptionService(String algorithm, int keySize, String iv, String salt) {
        this.algorithm = algorithm;
        this.keySize = keySize;
        this.iv = iv;
        this.salt = salt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public int getKeySize() {
        return keySize;
    }

    public void setKeySize(int keySize) {
        this.keySize = keySize;
    }

    public String getIv() {
        return iv;
    }

    public void setIv(String iv) {
        this.iv = iv;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }
}