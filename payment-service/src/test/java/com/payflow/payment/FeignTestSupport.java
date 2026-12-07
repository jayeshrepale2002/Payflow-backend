package com.payflow.payment;

import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class FeignTestSupport {

    private FeignTestSupport() { }

    private static Request request() {
        return Request.create(Request.HttpMethod.POST, "http://wallet-service/api/internal/wallet/transfer",
                Map.of(), new byte[0], StandardCharsets.UTF_8, new RequestTemplate());
    }

    public static FeignException conflict() {
        return new FeignException.Conflict("insufficient balance", request(), null, Map.of());
    }

    public static FeignException serviceUnavailable() {
        return new FeignException.ServiceUnavailable("unavailable", request(), null, Map.of());
    }
}