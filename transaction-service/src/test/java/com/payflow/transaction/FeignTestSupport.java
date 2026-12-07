package com.payflow.transaction;

import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class FeignTestSupport {

    private FeignTestSupport() { }

    private static Request request() {
        return Request.create(Request.HttpMethod.GET, "http://user-service/api/users/lookup",
                Map.of(), new byte[0], StandardCharsets.UTF_8, new RequestTemplate());
    }

    public static FeignException notFound() {
        return new FeignException.NotFound("not found", request(), null, Map.of());
    }

    public static FeignException serviceUnavailable() {
        return new FeignException.ServiceUnavailable("unavailable", request(), null, Map.of());
    }
}