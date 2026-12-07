package com.payflow.transaction.controller;

import com.payflow.transaction.dto.TransactionDtos.TransactionResponse;
import com.payflow.transaction.repository.TransactionRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/transactions")
public class AdminTransactionController {

    private final TransactionRepository txns;

    public AdminTransactionController(TransactionRepository txns) {
        this.txns = txns;
    }

    @GetMapping
    public List<TransactionResponse> all() {
        return txns.findTop200ByOrderByCreatedAtDesc().stream()
                .map(TransactionResponse::from)
                .toList();
    }
}