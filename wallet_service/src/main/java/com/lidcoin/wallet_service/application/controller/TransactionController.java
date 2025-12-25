package com.lidcoin.wallet_service.application.controller;

import com.lidcoin.wallet_service.application.dto.TransactionDTO;
import com.lidcoin.wallet_service.application.dto.TransferRequest;
import com.lidcoin.wallet_service.application.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionDTO> transfer(@Valid @RequestBody TransferRequest request) {
        TransactionDTO transaction = transactionService.transfer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionDTO> deposit(
            @RequestParam String address,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description) {
        TransactionDTO transaction = transactionService.deposit(address, amount, description);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionDTO> withdraw(
            @RequestParam String address,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description) {
        TransactionDTO transaction = transactionService.withdraw(address, amount, description);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @GetMapping("/wallet/{walletId}")
    public ResponseEntity<List<TransactionDTO>> getTransactionsByWallet(@PathVariable Long walletId) {
        List<TransactionDTO> transactions = transactionService.getTransactionsByWalletId(walletId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/hash/{hash}")
    public ResponseEntity<TransactionDTO> getTransactionByHash(@PathVariable String hash) {
        TransactionDTO transaction = transactionService.getTransactionByHash(hash);
        return ResponseEntity.ok(transaction);
    }

    @GetMapping("/range")
    public ResponseEntity<List<TransactionDTO>> getTransactionsByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<TransactionDTO> transactions = transactionService.getTransactionsByTimeRange(start, end);
        return ResponseEntity.ok(transactions);
    }
}