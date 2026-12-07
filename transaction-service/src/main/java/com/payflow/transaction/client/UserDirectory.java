package com.payflow.transaction.client;

import com.payflow.transaction.exception.ApiException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class UserDirectory {

    private static final Logger log = LoggerFactory.getLogger(UserDirectory.class);

    private final UserClient users;

    public UserDirectory(UserClient users) {
        this.users = users;
    }

    @Retry(name = "userService")
    @CircuitBreaker(name = "userService", fallbackMethod = "whenCircuitOpen")
    public UserSummary lookup(String email) {
        log.info("Calling user-service about {}", email);
        return users.lookup(email);
    }

    // used only when the fuse is OPEN: answer at once with a clear message
    public UserSummary whenCircuitOpen(String email, CallNotPermittedException e) {
        throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                "User service is busy, please try again in a few seconds");
    }
}