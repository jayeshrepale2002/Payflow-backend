package com.payflow.payment.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;

@Component
public class WalletGateway {

    private final WalletClient wallet;

    public WalletGateway(WalletClient wallet) {
        this.wallet = wallet;
    }

    @Retry(name = "wallet")
    @CircuitBreaker(name = "wallet")
    public void transfer(TransferRequest request) {
        wallet.transfer(request);
    }
}