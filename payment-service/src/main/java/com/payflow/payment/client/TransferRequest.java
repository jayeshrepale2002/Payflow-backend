package com.payflow.payment.client;

import java.math.BigDecimal;

public record TransferRequest(
        Long fromUserId,
        Long toUserId,
        BigDecimal amount,
        String reference) { }