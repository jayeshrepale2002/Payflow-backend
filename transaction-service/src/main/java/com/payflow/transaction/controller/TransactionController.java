package com.payflow.transaction.controller;

import com.payflow.transaction.dto.TransactionDtos.SendMoneyRequest;
import com.payflow.transaction.dto.TransactionDtos.TransactionResponse;
import com.payflow.transaction.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping
    public TransactionResponse send(@AuthenticationPrincipal Jwt jwt,
                                    @RequestHeader("Idempotency-Key") String idempotencyKey,
                                    @Valid @RequestBody SendMoneyRequest req) {
        Long userId = Long.valueOf(jwt.getSubject());
        String name = jwt.getClaimAsString("name");
        return TransactionResponse.from(service.initiate(userId, name, idempotencyKey, req));
    }

    @GetMapping
    public List<TransactionResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return service.listFor(Long.valueOf(jwt.getSubject())).stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public TransactionResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return TransactionResponse.from(service.getFor(Long.valueOf(jwt.getSubject()), id));
    }
}