package com.payflow.transaction.service;

import com.payflow.transaction.client.UserDirectory;
import com.payflow.transaction.client.UserSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ReceiverLookupService {

    private static final Logger log = LoggerFactory.getLogger(ReceiverLookupService.class);

    private final UserDirectory directory;

    public ReceiverLookupService(UserDirectory directory) {
        this.directory = directory;
    }

    @Cacheable(cacheNames = "receivers", key = "#email.trim().toLowerCase()")
    public UserSummary lookup(String email) {
        log.info("Cache miss: looking up {}", email);
        return directory.lookup(email);
    }
}