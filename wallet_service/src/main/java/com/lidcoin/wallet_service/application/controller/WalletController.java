package com.lidcoin.wallet_service.application.controller;

import com.lidcoin.wallet_service.application.dto.CreateWalletRequest;
import com.lidcoin.wallet_service.application.dto.WalletDTO;
import com.lidcoin.wallet_service.application.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public ResponseEntity<WalletDTO> createWallet(@Valid @RequestBody CreateWalletRequest request) {
        WalletDTO wallet = walletService.createWallet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(wallet);
    }

    @GetMapping("/address/{address}")
    public ResponseEntity<WalletDTO> getWalletByAddress(@PathVariable String address) {
        WalletDTO wallet = walletService.getWalletByAddress(address);
        return ResponseEntity.ok(wallet);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<WalletDTO>> getWalletsByUserId(@PathVariable String userId) {
        List<WalletDTO> wallets = walletService.getWalletsByUserId(userId);
        return ResponseEntity.ok(wallets);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WalletDTO> getWalletById(@PathVariable Long id) {
        WalletDTO wallet = walletService.getWalletById(id);
        return ResponseEntity.ok(wallet);
    }

    @GetMapping("/address/{address}/balance")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable String address) {
        BigDecimal balance = walletService.getBalance(address);
        return ResponseEntity.ok(balance);
    }

    @PostMapping("/address/{address}/lock")
    public ResponseEntity<Void> lockWallet(@PathVariable String address) {
        walletService.lockWallet(address);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/address/{address}/unlock")
    public ResponseEntity<Void> unlockWallet(@PathVariable String address) {
        walletService.unlockWallet(address);
        return ResponseEntity.noContent().build();
    }
}