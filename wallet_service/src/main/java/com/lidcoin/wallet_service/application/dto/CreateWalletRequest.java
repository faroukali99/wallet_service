package com.lidcoin.wallet_service.application.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateWalletRequest {

    @NotBlank(message = "User ID is required")
    private String userId;

    private String address;

    // Constructors
    public CreateWalletRequest() {}

    public CreateWalletRequest(String userId, String address) {
        this.userId = userId;
        this.address = address;
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}