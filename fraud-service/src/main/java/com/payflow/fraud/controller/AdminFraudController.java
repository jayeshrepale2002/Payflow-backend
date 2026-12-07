package com.payflow.fraud.controller;

import com.payflow.fraud.dto.FraudFlagResponse;
import com.payflow.fraud.entity.Decision;
import com.payflow.fraud.repository.FraudCheckRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/fraud-flags")
public class AdminFraudController {

    private final FraudCheckRepository checks;

    public AdminFraudController(FraudCheckRepository checks) {
        this.checks = checks;
    }

    @GetMapping
    public List<FraudFlagResponse> list() {
        return checks.findTop200ByDecisionOrderByCheckedAtDesc(Decision.REJECTED).stream()
                .map(FraudFlagResponse::from)
                .toList();
    }
}