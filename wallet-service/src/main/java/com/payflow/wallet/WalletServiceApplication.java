package com.payflow.wallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class WalletServiceApplication {

    public static void main(String[] args) {
        // newer Postgres images reject the legacy "Asia/Calcutta" name that some JVMs report
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        SpringApplication.run(WalletServiceApplication.class, args);
    }
}