package com.lidcoin.wallet_service.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class WalletDTO {

    private Long id;

    @NotBlank(message = "Address is required")
    private String address;

    @NotNull(message = "Balance is required")
    private BigDecimal balance;

    @NotBlank(message = "User ID is required")
    private String userId;

    private boolean isLocked;

    // Constructors
    public WalletDTO() {}

    public WalletDTO(Long id, String address, BigDecimal balance, String userId, boolean isLocked) {
        this.id = id;
        this.address = address;
        this.balance = balance;
        this.userId = userId;
        this.isLocked = isLocked;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }
}