package com.payflow.wallet.controller;

import com.payflow.wallet.dto.WalletDtos.TransferRequest;
import com.payflow.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/api/internal/wallet")
public class InternalWalletController {

    private final WalletService wallets;
    private final String internalKey;

    public InternalWalletController(WalletService wallets, @Value("${app.internal-key}") String internalKey) {
        this.wallets = wallets;
        this.internalKey = internalKey;
    }

    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(
            @RequestHeader(value = "X-Internal-Key", required = false) String key,
            @Valid @RequestBody TransferRequest req) {

        if (key == null || !MessageDigest.isEqual(
                key.getBytes(StandardCharsets.UTF_8), internalKey.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        wallets.transfer(req.fromUserId(), req.toUserId(), req.amount(), req.reference());
        return ResponseEntity.ok().build();
    }
}