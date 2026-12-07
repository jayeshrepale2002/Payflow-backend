package com.payflow.wallet.controller;

import com.payflow.wallet.dto.WalletDtos.AddMoneyRequest;
import com.payflow.wallet.dto.WalletDtos.WalletResponse;
import com.payflow.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService wallets;

    public WalletController(WalletService wallets) {
        this.wallets = wallets;
    }

    @GetMapping
    public WalletResponse get(@AuthenticationPrincipal Jwt jwt) {
        return WalletResponse.from(wallets.getWallet(userId(jwt)));
    }

    @PostMapping("/add-money")
    public WalletResponse addMoney(@AuthenticationPrincipal Jwt jwt,
                                   @Valid @RequestBody AddMoneyRequest req) {
        return WalletResponse.from(wallets.addMoney(userId(jwt), req.amount()));
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}