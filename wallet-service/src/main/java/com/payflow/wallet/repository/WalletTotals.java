package com.payflow.wallet.repository;

import java.math.BigDecimal;

public interface WalletTotals {

    Long getUserId();

    BigDecimal getBalance();

    BigDecimal getLedgerTotal();
}